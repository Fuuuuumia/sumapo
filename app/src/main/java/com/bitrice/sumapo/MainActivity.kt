package com.bitrice.sumapo

import android.os.Bundle
import android.os.Build

import android.Manifest

import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview

import android.content.pm.PackageManager
import android.content.Intent

import androidx.core.content.ContextCompat

import android.widget.Toast

import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothClass
import android.bluetooth.BluetoothHidDevice
import android.bluetooth.BluetoothManager
import android.bluetooth.BluetoothProfile
import android.bluetooth.BluetoothHidDeviceAppSdpSettings
import android.bluetooth.BluetoothDevice

//import android.hardware.hid.HidDevice

import com.bitrice.sumapo.ui.theme.SumapoTheme
import com.bitrice.sumapo.hid.HidReportDescriptor
import com.bitrice.sumapo.service.HidService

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

    //端末のAPIレベルに応じて必要な権限の許可状態を確認
    private fun ensurePermissions() {
        //実行環境のAPIレベルで必要なランタイム権限を確認
        val required = buildList {
            //必要な権限をひとつずつ確認
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                add(Manifest.permission.BLUETOOTH_CONNECT)
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                add(Manifest.permission.POST_NOTIFICATIONS)
            }
        }

        // required権限のうち未許可のものを抽出
        val missing = required.filter {
            ContextCompat.checkSelfPermission(this, it) != PackageManager.PERMISSION_GRANTED
        }

        if (missing.isEmpty()) {//未許可のランタイム権限がない
            startAndBindHidService()
        } else {//未許可のものがあるのでリクエスト
            requestPermissionsDialogue.launch(missing.toTypedArray())
        }
    }

    // SDP設定(SDP=Service Discovery Protocol,Bluetoothで接続先に自機の名前，機能等を宣言する(接続先機器がそれらを調べる))
    private val sdpSetting = BluetoothHidDeviceAppSdpSettings(
        "Sumapo",                               // 名前
        "pointing device work on sumartphone",  // 説明
        "bitrice",                              // 提供者
        BluetoothHidDevice.SUBCLASS1_KEYBOARD,     // 種類(キーボード＋マウス)
        HidReportDescriptor.DESCRIPTOR          // 説明書
    )

    //OSのBluetoothプロセスから通知され，アプリのBinder(バックグラウンド)スレッドで受信されるが，描画処理はメインスレッドでしかできないため
    private val executor by lazy {
        ContextCompat.getMainExecutor(this)
    }

    // Bluetooth HIDの登録，接続処理のOSからのコールバック
    private val hidCallback = object : BluetoothHidDevice.Callback() {

        //HIDとしてOSのHID Device機能に登録に登録されたかを検知
        override fun onAppStatusChanged(pluggedDevice: BluetoothDevice?, registered: Boolean) {
            Toast.makeText(this@MainActivity, "HID登録: $registered", Toast.LENGTH_SHORT).show()

            if (!registered) return

            // ペアリング済みの機器の中から、種類がコンピュータのものを探す
            val pc = bluetoothAdapter?.bondedDevices?.firstOrNull {
                it.bluetoothClass?.majorDeviceClass == BluetoothClass.Device.Major.COMPUTER
            }

            if (pc == null) {
                Toast.makeText(this@MainActivity, "ペアリング済みのPCがありません", Toast.LENGTH_LONG).show()
            } else {
                Toast.makeText(this@MainActivity, "${pc.name} に接続します", Toast.LENGTH_SHORT).show()
                bluetoothHidDevice?.connect(pc)   // 結果は onConnectionStateChanged に届く
            }


        }

        //機器への接続，切断を検知
        override fun onConnectionStateChanged(device: BluetoothDevice, state: Int) {
            val text = when (state) {
                BluetoothProfile.STATE_CONNECTED -> "接続: ${device.name}"
                BluetoothProfile.STATE_DISCONNECTED -> "切断"
                else -> "$state"
            }
            Toast.makeText(this@MainActivity, text, Toast.LENGTH_SHORT).show()
        }
    }
    private var bluetoothHidDevice: BluetoothHidDevice? = null

    //MainActivityのインスタンス生成からベースコンテキストが設定されるまでにgetSystemServiceを実行すると内部処理？で使うベースコンテキストが未設定で失敗するのでlazyでbluetoothAdapterが最初に参照されるときまで遅延する
    private val bluetoothAdapter: BluetoothAdapter? by lazy {
        getSystemService(BluetoothManager::class.java)?.adapter
    }
    private val profileListener = object : BluetoothProfile.ServiceListener {

        override fun onServiceConnected(profile: Int, proxy: BluetoothProfile) {
            if (profile == BluetoothProfile.HID_DEVICE) {
                bluetoothHidDevice = proxy as BluetoothHidDevice
                Toast.makeText(this@MainActivity, "HID proxy 取得", Toast.LENGTH_SHORT).show()
                bluetoothHidDevice?.registerApp(
                    sdpSetting,
                    null,
                    null,
                    executor,
                    hidCallback
                )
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
        val intent = Intent(this, HidService::class.java)
        ContextCompat.startForegroundService(this,intent)
        //bluetoothAdapter?.getProfileProxy(this, profileListener, BluetoothProfile.HID_DEVICE)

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

    //MainActivityの終了処理をオーバーライドし，HID Deviceから登録解除，プロキシの無効化
    override fun onDestroy(){
        bluetoothHidDevice?.unregisterApp()
        bluetoothAdapter?.closeProfileProxy(BluetoothProfile.HID_DEVICE,bluetoothHidDevice)
        bluetoothHidDevice = null

        //ユーザが画面を閉じた，かつ画面回転等によるMainActivityの終了ではない場合→ユーザによるアプリの終了と判断しHidServieを終了
        if(isFinishing && !isChangingConfigurations){
            stopService(
                Intent(
                    this,
                    HidService::class.java
                )
            )
        }
        super.onDestroy()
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