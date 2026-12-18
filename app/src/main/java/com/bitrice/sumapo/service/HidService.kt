package com.bitrice.sumapo.service

import android.os.IBinder
import android.os.Binder

import androidx.core.app.NotificationCompat
import androidx.core.app.ServiceCompat
import androidx.core.content.ContextCompat

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service

import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothClass
import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothHidDevice
import android.bluetooth.BluetoothHidDeviceAppSdpSettings
import android.bluetooth.BluetoothManager
import android.bluetooth.BluetoothProfile

import android.content.Intent
import android.content.pm.ServiceInfo

import android.widget.Toast

import com.bitrice.sumapo.hid.HidReportDescriptor
import com.bitrice.sumapo.hid.HidReports


//Serviceクラスを継承するHidServiceクラス
class HidService : Service() {

    // 接続中のデバイス．接続されていないときはnull
    private var connectedHost: BluetoothDevice? = null

    // SDP設定(SDP=Service Discovery Protocol,Bluetoothで接続先に自機の名前，機能等を宣言する(接続先機器がそれらを調べる))
    private val sdpSetting = BluetoothHidDeviceAppSdpSettings(
        "Sumapo",                               // 名前
        "pointing device work on sumartphone",  // 説明
        "bitrice",                              // 提供者
        BluetoothHidDevice.SUBCLASS1_COMBO,     // 種類(キーボード＋マウス)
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
            Toast.makeText(
                this@HidService,
                "HID登録: $registered",
                Toast.LENGTH_SHORT
            ).show()

            if (!registered) return

            // ペアリング済みの機器の中から、種類がコンピュータのものを探す
            val pc = bluetoothAdapter?.bondedDevices?.firstOrNull {
                it.bluetoothClass?.majorDeviceClass == BluetoothClass.Device.Major.COMPUTER
            }

            if (pc == null) {
                Toast.makeText(
                    this@HidService,
                    "ペアリング済みのデバイスがありません",
                    Toast.LENGTH_LONG
                ).show()
            } else {
                Toast.makeText(
                    this@HidService,
                    "${pc.name} に接続します",
                    Toast.LENGTH_SHORT
                ).show()
                bluetoothHidDevice?.connect(pc)   // 結果は onConnectionStateChanged に届く
            }


        }

        //機器への接続，切断を検知(接続時は接続先をconnectedHostに保持し，切断時に破棄)
        override fun onConnectionStateChanged(device: BluetoothDevice, state: Int) {
            when (state) {
                BluetoothProfile.STATE_CONNECTED -> connectedHost = device
                BluetoothProfile.STATE_DISCONNECTED -> if (connectedHost == device) connectedHost = null
            }
            val text = when (state) {
                BluetoothProfile.STATE_CONNECTED -> "接続: ${device.name}"
                BluetoothProfile.STATE_DISCONNECTED -> "切断"
                else -> "$state"
            }
            Toast.makeText(this@HidService, text, Toast.LENGTH_SHORT).show()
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
                Toast.makeText(
                    this@HidService,
                    "HID proxy 取得",
                    Toast.LENGTH_SHORT
                ).show()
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

    //ID_KEYBOARDへレポート送信
    fun sendKey(key: HidReports.Key){
        //プロキシが取得され接続が確立しているか確認
        val hid = bluetoothHidDevice ?: return
        val host = connectedHost ?:return

        //キー押下レポートを送信
        hid.sendReport(
            host,
            HidReportDescriptor.ID_KEYBOARD,
            HidReports.keyPress(key)
        )
        //キー解放レポートを送信
        hid.sendReport(
            host,
            HidReportDescriptor.ID_KEYBOARD,
            HidReports.keyRelease()
        )
    }

    //onCreateをオーバーライド
    override fun onCreate() {
        super.onCreate()
        startAsForeground()
        bluetoothAdapter?.getProfileProxy(
            this,
            profileListener,
            BluetoothProfile.HID_DEVICE)
    }

    //MainActivityでstartForegroundServiceが実行されたら起動．返り値START_STICKYはServiceが強制終了された場合にリソースに余裕があれば再起動するの意
    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        return START_STICKY
    }

    //MainActivity外からタスキルされた場合に自身を終了する
    override fun onTaskRemoved(rootIntent: Intent?) {
        stopSelf()
        super.onTaskRemoved(rootIntent)
    }

    //終了時
    override fun onDestroy(){
        bluetoothHidDevice?.unregisterApp()
        bluetoothAdapter?.closeProfileProxy(BluetoothProfile.HID_DEVICE,bluetoothHidDevice)
        bluetoothHidDevice = null
        super.onDestroy()
    }

    //Binderクラスを継承するインナークラスをつくる(ここからHidServiceのメソッドにアクセス可能)
    inner class LocalBinder : Binder() {
        fun getService() : HidService = this@HidService
    }

    private val binder = LocalBinder()

    //bindServiceで接続を要求されたときに上記のLocalBinder(HidServiceにアクセス可)を返す．MainActivityはこれを介してsendKeyを実行
    override fun onBind(intent: Intent?): IBinder? = binder

    //フォアグラウンドサービスの開始
    private fun startAsForeground(){
        val manager = getSystemService(NotificationManager::class.java)
        manager.createNotificationChannel(
            NotificationChannel(
                CHANNEL_ID,
                "HID接続",
                NotificationManager.IMPORTANCE_LOW
            )
        )
        //メソッドチェーンで通知のプロパティを記述
        val notification: Notification = NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle("sumapo") //名前
            .setContentText("waiting as HID device") //本文
            .setSmallIcon(android.R.drawable.stat_sys_data_bluetooth) //アイコン
            .setOngoing(true) //消去を認めない
            .build()

        //Serviceをフォアグラウンドで開始(通知の出力を理由にサービスを例外的にフォアグラウンドにセット)
        ServiceCompat.startForeground(
            this,
            NOTIFICATION_ID, //要求の根拠となる通知のID
            notification,  //根拠となる通知本体
            ServiceInfo.FOREGROUND_SERVICE_TYPE_CONNECTED_DEVICE
        )
    }

    //通知チャネル等の定義
    companion object {
        private const val CHANNEL_ID = "hid_service"
        private const val NOTIFICATION_ID = 1
    }

    // マウスの移動量を送信
    fun sendMouseMove(dx: Int, dy: Int) {
        val hid = bluetoothHidDevice ?: return
        val host = connectedHost ?: return

        if (dx == 0 && dy == 0) return

        hid.sendReport(
            host,
            HidReportDescriptor.ID_MOUSE,
            HidReports.mouseMove(dx, dy)
        )
    }
}