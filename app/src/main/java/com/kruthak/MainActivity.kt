package com.kruthak.smartgrocery

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.net.Uri
import android.os.Bundle
import android.provider.MediaStore
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.Button
import androidx.compose.material.Card
import androidx.compose.material.Text
import androidx.compose.material.TopAppBar
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.kruthak.smartgrocery.ocr.OcrProcessor
import com.kruthak.smartgrocery.recipes.RecipeGenerator
import com.kruthak.smartgrocery.ui.GroceryViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import io.coil.compose.AsyncImage

class MainActivity : ComponentActivity() {

    private val takePicture = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val bitmap = result.data?.extras?.get("data") as? Bitmap
            bitmap?.let {
                // pass to ViewModel / OCR
                currentBitmap = it
                viewModel.processBitmap(it)
            }
        }
    }

    private var currentBitmap: Bitmap? = null
    private lateinit var viewModel: GroceryViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        viewModel = GroceryViewModel(applicationContext)
        setContent {
            val uiState by viewModel.uiState.collectAsState()
            Column(modifier = Modifier.fillMaxSize().padding(8.dp)) {
                TopAppBar(title = { Text("Kruthak - Grocery → Recipe") })
                Spacer(modifier = Modifier.height(8.dp))
                Row {
                    Button(onClick = { requestCameraAndOpen() }) { Text("Capture List (Camera)") }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(onClick = { viewModel.useSampleText() }) { Text("Use Sample") }
                }
                Spacer(modifier = Modifier.height(12.dp))
                LazyColumn {
                    item {
                        Card(modifier = Modifier.fillMaxWidth().padding(4.dp)) {
                            Column(modifier = Modifier.padding(8.dp)) {
                                Text("Raw OCR Text:")
                                BasicTextField(value = uiState.rawText, onValueChange = { viewModel.updateRawText(it) }, modifier = Modifier.fillMaxWidth().height(100.dp))
                            }
                        }
                    }
                    item {
                        Card(modifier = Modifier.fillMaxWidth().padding(4.dp)) {
                            Column(modifier = Modifier.padding(8.dp)) {
                                Text("Structured Ingredients:")
                                uiState.ingredients.forEach { ing ->
                                    Text(text = "- ${'$'}{ing.name} : ${'$'}{ing.quantity} ${'$'}{ing.unit}")
                                }
                            }
                        }
                    }
                    item {
                        Card(modifier = Modifier.fillMaxWidth().padding(4.dp)) {
                            Column(modifier = Modifier.padding(8.dp)) {
                                Text("Suggested Recipes:")
                                uiState.recipes.forEach { r ->
                                    Text(text = "• ${'$'}{r.title}")
                                    Text(text = "  Ingredients: ${'$'}{r.ingredients.joinToString(", ")}")
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    private fun requestCameraAndOpen() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(arrayOf(Manifest.permission.CAMERA), 101)
        } else {
            openCamera()
        }
    }
    private fun openCamera() {
        val intent = Intent(MediaStore.ACTION_IMAGE_CAPTURE)
        takePicture.launch(intent)
    }
}
