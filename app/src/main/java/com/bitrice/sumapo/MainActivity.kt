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
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothHidDevice
import android.bluetooth.BluetoothManager
import android.bluetooth.BluetoothProfile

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

    var bluetoothHidDevice: BluetoothHidDevice? = null

    //MainActivityのインスタンス生成からベースコンテキストが設定されるまでにgetSystemServiceを実行すると内部処理？で使う引数が足りず失敗するのでlazyでbluetoothAdapterが最初に参照されるときまで遅延する
    private val bluetoothAdapter: BluetoothAdapter? by lazy {
        getSystemService(BluetoothManager::class.java)?.adapter
    }
    private val profileListener = object : BluetoothProfile.ServiceListener {

        override fun onServiceConnected(profile: Int, proxy: BluetoothProfile) {
            if (profile == BluetoothProfile.HID_DEVICE) {
                bluetoothHidDevice = proxy as BluetoothHidDevice
                Toast.makeText(this@MainActivity, "HID proxy 取得", Toast.LENGTH_SHORT).show()
            }
        }

        override fun onServiceDisconnected(profile: Int) {
            if (profile == BluetoothProfile.HID_DEVICE) {
                bluetoothHidDevice = null
            }
        }
    }

    //
    private fun startAndBindHidService() {
        Toast.makeText(this, "権限ゲット＋HIDサービす起動", Toast.LENGTH_SHORT).show()


// Establish connection to the proxy.
        bluetoothAdapter?.getProfileProxy(this, profileListener, BluetoothProfile.HID_DEVICE)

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

        }
        ensurePermissions()
    }

    //MainActivityの終了処理をオーバーライドし，Bluetoothアダプタの解放とプロキシの無効化
    override fun onDestroy(){
        super.onDestroy()
        bluetoothAdapter?.closeProfileProxy(BluetoothProfile.HID_DEVICE,bluetoothHidDevice)
        bluetoothHidDevice = null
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