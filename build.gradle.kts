import java.io.BufferedReader
import java.io.InputStreamReader
import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.URL

plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.kotlin.android) apply false
    alias(libs.plugins.kotlin.compose) apply false
}

tasks.register("autoCommentSource") {
    group = "AI Tools"
    description = "Generate AI-based code comments for each source file (chunking + larger max_tokens)"

    val sourceDirs = listOf(
        file("app/src/main/java"),
        file("app/src/main/kotlin")
    )
    val outputDir = file("$buildDir/ai_commented")
    val chunkSizeChars = 3000 // safe chunk size (approx tokens) — tune if needed
    val maxTokensPerRequest = 2000 // increase to allow longer responses

    doLast {
        outputDir.mkdirs()

        // Load API key
        val localProps = java.util.Properties()
        val localFile = rootProject.file("local.properties")
        if (!localFile.exists()) throw GradleException("❌ local.properties not found at: ${localFile.absolutePath}")
        localFile.inputStream().use { localProps.load(it) }
        val openAiKey = localProps.getProperty("OPENAI_API_KEY")?.trim()
            ?: throw GradleException("❌ OPENAI_API_KEY not found or empty in local.properties")

        println("✅ OPENAI_API_KEY loaded (prefix: ${openAiKey.take(6)}****)")


        fun callOpenAi(prompt: String, maxTokens: Int = 4000, retries: Int = 2): String {
            var attempt = 0
            while (true) {
                try {
                    val connection = URL("https://api.openai.com/v1/chat/completions")
                        .openConnection() as HttpURLConnection
                    connection.requestMethod = "POST"
                    connection.setRequestProperty("Content-Type", "application/json")
                    connection.setRequestProperty("Authorization", "Bearer $openAiKey")
                    connection.doOutput = true

                    val payload = """
                {
                  "model": "gpt-4o-mini",
                  "messages": [{"role": "user", "content": ${prompt.quoteJson()}}],
                  "max_tokens": $maxTokens,
                  "temperature": 0.2
                }
            """.trimIndent()

                    OutputStreamWriter(connection.outputStream).use { it.write(payload) }

                    val response = BufferedReader(InputStreamReader(connection.inputStream)).use { it.readText() }

                    // ✅ Safe content extraction without regex
                    val contentIndex = response.indexOf("\"content\":")
                    if (contentIndex != -1) {
                        val start = response.indexOf('"', contentIndex + 10) + 1
                        var end = start
                        var escaped = false
                        while (end < response.length) {
                            val c = response[end]
                            if (c == '"' && !escaped) break
                            escaped = (c == '\\' && !escaped)
                            end++
                        }
                        val raw = response.substring(start, end)
                        return raw
                            .replace("\\n", "\n")
                            .replace("\\\"", "\"")
                            .replace("\\\\", "\\")
                            .trim()
                    }

                    println("⚠️ Could not extract 'content', returning full response.")
                    return response

                } catch (e: Exception) {
                    attempt++
                    if (attempt > retries) throw e
                    println("⚠️ OpenAI request failed (attempt $attempt). Retrying in ${attempt * 1000}ms: ${e.message}")
                    Thread.sleep((attempt * 1000).toLong())
                }
            }
        }



        // chunking helper (split by lines so we don't cut code mid-line when possible)
        fun chunkText(text: String, chunkSize: Int): List<String> {
            if (text.length <= chunkSize) return listOf(text)
            val lines = text.split("\n")
            val chunks = mutableListOf<String>()
            var current = StringBuilder()
            for (line in lines) {
                if (current.length + line.length + 1 > chunkSize) {
                    chunks.add(current.toString())
                    current = StringBuilder()
                }
                if (current.isNotEmpty()) current.append("\n")
                current.append(line)
            }
            if (current.isNotEmpty()) chunks.add(current.toString())
            return chunks
        }

        sourceDirs.filter { it.exists() }.forEach { dir ->
            dir.walkTopDown()
                .filter { it.isFile && it.extension in listOf("kt", "java") }
                .forEach { file ->
                    println("🧠 Preparing to comment: ${file.relativeTo(projectDir)}")

                    val original = file.readText()
                    val chunks = chunkText(original, chunkSizeChars)
                    val commentedChunks = mutableListOf<String>()

                    chunks.forEachIndexed { idx, chunk ->
                        println("   - Processing chunk ${idx + 1}/${chunks.size} (approx ${chunk.length} chars)")
                        val prompt = """
                            You are an expert Kotlin/Java code commenter.
                            For the code below, insert concise, clear inline comments explaining the purpose and logic.
                            Keep original formatting and indentation. Do NOT add or remove code, only add comments.
                            Only respond with the full commented code for the chunk (no explanations).
                            
                            --- CHUNK START ---
                            $chunk
                            --- CHUNK END ---
                        """.trimIndent()

                        val responseText = try {
                            callOpenAi(prompt, maxTokensPerRequest)
                        } catch (ex: Exception) {
                            println("⚠️ Failed to get comments for chunk ${idx + 1}: ${ex.message}")
                            // fallback: keep original chunk unmodified
                            chunk
                        }

                        commentedChunks.add(responseText)
                        // small pause to be gentle on API
                        Thread.sleep(250)
                    }

                    // Recombine commented chunks
                    /*val finalCommented = commentedChunks.joinToString("\n")
                    val outputFile = outputDir.resolve(file.relativeTo(dir))
                    outputFile.parentFile.mkdirs()
                    outputFile.writeText(finalCommented.trim().removeSuffix("\""))

                    println("✅ Wrote commented file: ${outputFile.absolutePath}")*/
                    // Recombine commented chunks and overwrite original file
                   /* val finalCommented = commentedChunks.joinToString("\n")
                    file.writeText(finalCommented.trim().removeSuffix("\""))*/
                    // Recombine chunks and clean unwanted markdown fences
                    val finalCommented = commentedChunks.joinToString("\n")
                        .replace("```kotlin", "")
                        .replace("```", "")
                        .trim()
                        .removeSuffix("\"")

                    // Option 1: Overwrite original file
                    file.writeText(finalCommented)

                    println("✅ Updated source file in place: ${file.absolutePath}")

                }
        }

        println("✅ All source files updated in place successfully.")
    }
}

fun String.quoteJson(): String =
    "\"" + this.replace("\\", "\\\\")
        .replace("\"", "\\\"")
        .replace("\n", "\\n") + "\""

fun String.unescapeJson(): String =
    this.replace("\\n", "\n").replace("\\\"", "\"").replace("\\\\", "\\")
