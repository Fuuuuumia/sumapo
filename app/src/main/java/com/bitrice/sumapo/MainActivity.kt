package com.bitrice.sumapo

import android.os.Bundle
import android.os.Build
import android.os.IBinder

import android.Manifest

import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothManager

import androidx.core.content.ContextCompat

import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Button
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.unit.dp
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.remember
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.material3.Text
import androidx.compose.ui.Modifier
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue

import android.content.pm.PackageManager
import android.content.Intent
import android.content.ServiceConnection
import android.content.ComponentName
import android.content.Context

import android.view.KeyEvent
import android.view.WindowManager

import android.widget.Toast

/* ジャイロセンサ値取得用 */
import android.hardware.Sensor
import android.hardware.SensorManager
import android.util.Log

import com.bitrice.sumapo.input.VolumeKeyHandler
import com.bitrice.sumapo.ui.theme.SumapoTheme
import com.bitrice.sumapo.service.HidService
import com.bitrice.sumapo.hid.Keycode
import com.bitrice.sumapo.input.GyroListener
import com.bitrice.sumapo.ui.HostListScreen

import com.bitrice.sumapo.ui.control.Trackpad

class MainActivity : ComponentActivity() {

//-----ランタイム権限の検証-----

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
            //BluetoothAdapterの有効化
            ensureEnableBluetooth()
        } else {//未許可のものがあるのでリクエスト
            requestPermissionsDialogue.launch(missing.toTypedArray())
        }
    }

    //ランタイム権限をリクエスト
    private val requestPermissionsDialogue = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ){
            permissions ->
        val connectGranted = permissions[Manifest.permission.BLUETOOTH_CONNECT] ?: true
        if (connectGranted){
            //BluetoothAdapterの有効化
            ensureEnableBluetooth()
        } else {
            Toast.makeText(this,
                "スマポによるBluetoothの使用を許可してください",
                Toast.LENGTH_LONG
            ).show()
        }
    }

//-----BluetoothAdapter(端末Bluetooth機能)の状態管理-----

    //BluetoothAdapterへの参照を取得
    private val bluetoothAdapter: BluetoothAdapter? by lazy {
        getSystemService(BluetoothManager::class.java)?.adapter
    }

    //BluetoothAdapterが有効であることを確認
    private fun ensureEnableBluetooth() {
        val adapter = bluetoothAdapter
        when{
            //BluetoothAdapterが参照できなければBluetooth非対応として処理
            adapter == null ->
                Toast.makeText(
                    this,
                    "このデバイスはBluetoothに対応していません",
                    Toast.LENGTH_LONG
                ).show()
            //BluetoothAdapterが無効ならダイアログで有効化を求める
            !adapter.isEnabled ->
                //Bluetoothの有効化を求める
                requestEnableBluetoothDialogue.launch(Intent(BluetoothAdapter.ACTION_REQUEST_ENABLE))
            //HidServiceを起動
            else -> startHidService()
        }
    }

    //BluetoothAdapterの有効化を求める
    private val requestEnableBluetoothDialogue = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ){
        result ->
        if(result.resultCode == RESULT_OK){
            //HidServiceを起動
            startHidService()
        } else {
            Toast.makeText(
                this,
                "スマポを使うにはBluetoothをオンにしてください",
                Toast.LENGTH_LONG
            ).show()
        }
    }

    //ペアリングを要求されたら権限を確認する
    private fun requestPairing() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S &&
            ContextCompat.checkSelfPermission(this, Manifest.permission.BLUETOOTH_ADVERTISE)
            != PackageManager.PERMISSION_GRANTED
        ) {
            //検出可能にする権限を得る
            requestAdvertisePermission.launch(Manifest.permission.BLUETOOTH_ADVERTISE)
        } else {
            //検出可能にする
            launchDiscoverable()
        }
    }

    // スマホをホストから検出可能にする権限を得るダイアログ
    private val requestAdvertisePermission = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) {
        granted ->
        if (granted){
            //検出可能にする
            launchDiscoverable()
        }
        else Toast.makeText(
            this,
            "ペアリングには『付近のデバイス』の許可が必要です",
            Toast.LENGTH_LONG
        ).show()
    }

    // スマホをホストから検出可能にする
    private fun launchDiscoverable() {
        val intent = Intent(BluetoothAdapter.ACTION_REQUEST_DISCOVERABLE).apply {
            putExtra(BluetoothAdapter.EXTRA_DISCOVERABLE_DURATION, 120)
        }
        requestDiscoverableDialogue.launch(intent)
    }

    //スマホをホストから検出可能にするダイアログ
    private val requestDiscoverableDialogue = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ){
        result ->
        if(result.resultCode == RESULT_CANCELED){
            Toast.makeText(
                this,
                "スマートフォンの設定画面からも検出可能にすることができます",
                Toast.LENGTH_LONG
            ).show()
        } else {
            val name = bluetoothAdapter?.name ?: "このスマホ"
            Toast.makeText(
                this,
                "PCの Bluetooth設定>デバイスの追加 から $name を選んでください(120秒間)",
                Toast.LENGTH_LONG
            ).show()
        }
    }


//-----HidService管理-----

    //HidServiceを起動
    private fun startHidService() {
        Toast.makeText(
            this,
            "権限ゲット＋HIDサービす起動",
            Toast.LENGTH_SHORT
        ).show()
        val intent = Intent(this, HidService::class.java)
        //HidServiceを起動
        ContextCompat.startForegroundService(this,intent)
        //HidServiceをバインド
        bindService(intent, connection, Context.BIND_AUTO_CREATE)
    }

    // バインドしたHidServiceを保持．バインドしていなければ null
    private var hidService by mutableStateOf<HidService?>(null)

    // HidServiceとのバインド状態を受け取るコールバック
    private val connection = object : ServiceConnection {
        //バインド確立時
        override fun onServiceConnected(name: ComponentName?, service: IBinder?) {
            hidService = (service as HidService.LocalBinder).getService()
        }
        //バインド破棄時
        override fun onServiceDisconnected(name: ComponentName?) {
            hidService = null
        }
    }

    //キー押下時の挙動を登録
    private val volumeKeyHandler = VolumeKeyHandler(
        onNext = { hidService?.sendKey(Keycode.PAGE_DOWN) },
        onPrev = { hidService?.sendKey(Keycode.PAGE_UP) },
    )

    //キー押下をVolumekeyHandlerに転送
    override fun onKeyDown(keyCode: Int, event: KeyEvent): Boolean =
        volumeKeyHandler.onKeyDown(keyCode, event)  || super.onKeyDown(keyCode, event)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        enableEdgeToEdge()
        setContent {
            SumapoTheme {
                var padOpen by rememberSaveable { mutableStateOf(false) }
                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    bottomBar = {
                        Button(
                            onClick = { padOpen = !padOpen },
                            enabled = hidService != null || padOpen,
                            modifier = Modifier
                                .navigationBarsPadding()
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 8.dp)
                        ) {
                            Text(if (padOpen) "トラックパッドを閉じる" else "トラックパッドを開く")
                        }
                    }
                ) { innerPadding ->
                    val service = hidService
                    if (service == null){
                        Text("起動中⋯",modifier = Modifier.padding(innerPadding))
                    }  else {
                        val state by service.connectionState.collectAsState()
                        val hosts = remember(state) {
                            service.hostCandidates()
                        }
                        val autoAddress by service.autoConnectAddress.collectAsState()
                        Box(Modifier.fillMaxSize().padding(innerPadding)) {
                            HostListScreen(
                                hosts = hosts,
                                state = state,
                                autoConnectAddress = autoAddress,
                                onToggleAutoConnect = {
                                    device->
                                        service.setAutoConnect(
                                            if(device.address == autoAddress){
                                                null
                                            } else {
                                                device
                                            }
                                        )

                                },
                                onSelect = {
                                    service.connectTo(it)
                                },
                                onPairRequest = {
                                    requestPairing()
                                },
                                modifier = Modifier.fillMaxSize(),
                            )
                            AnimatedVisibility(
                                visible = padOpen,
                                enter = slideInVertically { it },
                                exit = slideOutVertically { it }
                            ) {
                                Trackpad(
                                    modifier = Modifier.fillMaxSize().padding(top = 12.dp),
                                    onClick = service::sendLeftClick,
                                    onRightClick = service::sendRightClick,
                                    onMouseMove = service::sendMouseMove,
                                    onWheel = service::sendWheel
                                )
                            }
                        }
                    }
                }
            }

        }
        ensurePermissions()
    }

    private val gyroListener = GyroListener()
    private val sensorManager by lazy {
        getSystemService(Context.SENSOR_SERVICE) as SensorManager
    }

    /* 画面がビルドされた後, ジャイロセンサの値を読み取り */
    override fun onResume(){
        super.onResume()
        val gyro = sensorManager.getDefaultSensor(Sensor.TYPE_GYROSCOPE) // ジャイロを探す．TYPE_GYROSCOPEは回転率

        if (gyro == null) {
            Log.w("gyro", "ジャイロセンサの読み込み失敗")
            return
        }

        val registered = sensorManager.registerListener(
            gyroListener, gyro, SensorManager.SENSOR_DELAY_UI
        )

        Log.d("gyro", "Listener: $registered")
    }

    override fun onPause() {
        sensorManager.unregisterListener(gyroListener)
        super.onPause()
    }

    //MainActivityの終了処理をオーバーライドし，HID Deviceから登録解除，プロキシの無効化
    override fun onDestroy(){
        //HidServiceとのバインドを解除
        if (hidService != null) {
            unbindService(connection)
            hidService = null
        }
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

@Preview(showBackground = true)
@Composable
fun TrackpadPreview() {
    SumapoTheme {
        Trackpad(modifier = Modifier.fillMaxSize())
    }
}
