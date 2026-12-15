package com.bitrice.sumapo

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
import androidx.core.content.ContextCompat
import com.bitrice.sumapo.ui.theme.SumapoTheme
import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts

class MainActivity : ComponentActivity() {

    private val requestPermissionsDialogue = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ){
            permissions ->
        val connectGranted = permissions[Manifest.permission.BLUETOOTH_CONNECT] ?: true
        if (connectGranted){
            startAndBindHidService()
        }else {
            Toast.makeText(this, "スマポによるBluetoothの使用を許可してください", Toast.LENGTH_LONG)
                .show()
        }
    }

    private fun ensurePermissions(){
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S){
            val granted = ContextCompat.checkSelfPermission(
                this, Manifest.permission.BLUETOOTH_CONNECT
            ) == PackageManager.PERMISSION_GRANTED

            if(granted){
                startAndBindHidService()
            } else {
                requestPermissionsDialogue.launch(
                    arrayOf(Manifest.permission.BLUETOOTH_CONNECT)
                )
            }
        }else{
            startAndBindHidService()
        }
    }

    private fun startAndBindHidService() {
        Toast.makeText(this, "権限ゲット＋HIDサービす起動", Toast.LENGTH_SHORT).show()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SumapoTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    Greeting(
                        name = "Android",
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
            ensurePermissions()
        }
    }
}

@Composable
fun Greeting(name: String, modifier: Modifier = Modifier) {
    Text(
        text = "Hello $name!",
        modifier = modifier
    )
}

@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    SumapoTheme {
        Greeting("Android")
    }
}