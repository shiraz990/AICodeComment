package com.systemsltd.sampleapplication_ai

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.systemsltd.sampleapplication_ai.ui.theme.SampleApplicationAITheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState) // Call the superclass method to perform default initialization
        enableEdgeToEdge() // Enable edge-to-edge display for a fullscreen experience
        setContent { // Set the content view for the activity using Jetpack Compose
            SampleApplicationAITheme { // Apply the custom theme for the application
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding -> // Create a Scaffold layout that fills the max size
                    Greeting(
                        name = "Android", // Pass the name "Android" to the Greeting composable
                        modifier = Modifier.padding(innerPadding) // Apply padding based on the inner padding of the Scaffold
                    )
                }
            }
        }
    }
}

@Composable
fun Greeting(name: String, modifier: Modifier = Modifier) {
    Text(
        text = "Hello $name!", // Display a greeting message with the provided name
        modifier = modifier // Apply any additional modifiers passed to the function
    )
}

@Preview(showBackground = true) // Annotation to generate a preview of the composable
@Composable
fun GreetingPreview() {
    SampleApplicationAITheme { // Apply the custom theme for the preview
        Greeting("Android") // Preview the Greeting composable with the name "Android"
    }
}