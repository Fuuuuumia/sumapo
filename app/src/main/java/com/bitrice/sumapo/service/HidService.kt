package com.bitrice.sumapo.service

import android.os.IBinder
import android.os.Binder

import androidx.core.app.NotificationCompat
import androidx.core.app.ServiceCompat
import androidx.core.content.ContextCompat

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn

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
import com.bitrice.sumapo.data.AutoConnectStore


//Serviceクラスを継承するHidServiceクラス
class HidService : Service() {

    // -----設定・状態値-----

    //BluetoothAdapterへの参照を取得
    //MainActivityのインスタンス生成からベースコンテキストが設定されるまでにgetSystemServiceを実行すると内部処理？で使うベースコンテキストが未設定で失敗するのでlazyでbluetoothAdapterが最初に参照されるときまで遅延する
    private val bluetoothAdapter: BluetoothAdapter? by lazy {
        getSystemService(BluetoothManager::class.java)?.adapter
    }

    @Volatile
    private var bluetoothHidDevice: BluetoothHidDevice? = null

    // 接続中のデバイス．接続されていないときはnull
    @Volatile
    private var connectedHost: BluetoothDevice? = null
        set(value) {
            pendingMoves.seal()
            field = value
        }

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

    private val binder = LocalBinder()

    // -----Serviceライフサイクル処理-----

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

    //bindServiceで接続を要求されたときに上記のLocalBinder(HidServiceにアクセス可)を返す．MainActivityはこれを介してsendKeyを実行
    override fun onBind(intent: Intent?): IBinder? = binder

    //MainActivity外からタスキルされた場合に自身を終了する
    override fun onTaskRemoved(rootIntent: Intent?) {
        stopSelf()
        super.onTaskRemoved(rootIntent)
    }

    //終了時
    override fun onDestroy(){
        serviceScope.cancel()
        bluetoothHidDevice?.unregisterApp()
        bluetoothAdapter?.closeProfileProxy(BluetoothProfile.HID_DEVICE,bluetoothHidDevice)
        bluetoothHidDevice = null
        super.onDestroy()
    }

    // -----Bluetooth HID関連処理（プロキシ取得，HID登録，機器としての振る舞い）-----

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
                connectedHost = null
                _connectionState.value = HidConnectionState.NotRegistered
            }
        }
    }

    // Bluetooth HIDの登録，接続処理のOSからのコールバック
    private val hidCallback = object : BluetoothHidDevice.Callback() {

        //HIDとしてOSのHID Device機能に登録に登録されたかを検知
        override fun onAppStatusChanged(pluggedDevice: BluetoothDevice?, registered: Boolean) {

            //アプリのHID Deviceへの登録状態をHidConnectionStateへ反映
            _connectionState.value =
                if (registered) HidConnectionState.Ready else HidConnectionState.NotRegistered

            Toast.makeText(
                this@HidService,
                "HID登録: $registered",
                Toast.LENGTH_SHORT
            ).show()

            if (!registered) return

            // ペアリング済みの機器の中から、種類がコンピュータのものを探す
            serviceScope.launch {
                //自動接続端末が設定されているか確認，設定されていなければ無視
                val address = autoConnectStore.address.first() ?: return@launch
                val pc = bluetoothAdapter?.bondedDevices?.firstOrNull { it.address == address }
                // スマホ側でペアリング解除されている場合は自動接続設定を消去
                if (pc == null) {
                    autoConnectStore.set(null)
                } else {
                    bluetoothHidDevice?.connect(pc)
                }
            }


        }

        //機器への接続，切断を検知(接続時は接続先をconnectedHostに保持し，切断時に破棄.同時にHidConnectionStateを更新)
        override fun onConnectionStateChanged(device: BluetoothDevice, state: Int) {
            when (state) {
                //接続中なら
                BluetoothProfile.STATE_CONNECTING ->
                    _connectionState.value = HidConnectionState.Connecting(device)
                //接続済みなら
                BluetoothProfile.STATE_CONNECTED -> {
                    connectedHost = device
                    _connectionState.value = HidConnectionState.Connected(device)
                }
                //切断されたら
                BluetoothProfile.STATE_DISCONNECTED ->
                    if (connectedHost == device || connectedHost == null) {
                        connectedHost = null
                        _connectionState.value = HidConnectionState.Ready
                    }
            }
        }
    }

    // -----Activityへ提供する機能-----

    // HidServiceが起動している間だけ動くコルーチンを保持
    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
    private val autoConnectStore by lazy { AutoConnectStore(this) }

    // 画面に公開する．stateIn で Flow を StateFlow に変える
    val autoConnectAddress: StateFlow<String?> by lazy {
        autoConnectStore.address.stateIn(serviceScope, SharingStarted.Eagerly, null)
    }

    // 画面から呼ぶ
    fun setAutoConnect(device: BluetoothDevice?) {
        serviceScope.launch { autoConnectStore.set(device?.address) }
    }

    //現在の接続状態
    private val _connectionState = MutableStateFlow<HidConnectionState>(HidConnectionState.NotRegistered)
    //Activityに現在の接続状態を公開する
    val connectionState: StateFlow<HidConnectionState> = _connectionState.asStateFlow()

    //Host候補を取得(Host候補=ペアリング済みデバイス(bondedDevices)に含まれる，かつデバイスクラスがCOMPUTER)
    fun hostCandidates(): List<BluetoothDevice> =
        //デバイスのBluetoothアダプタにペアリング済み端末を問い合わせ
        bluetoothAdapter?.bondedDevices
            //BluetoothClass(Bluetooth Classic端末の機器情報)のMajor Device Class(主要な分類)がCOMPUTERの端末を絞り込む
            ?.filter{
                it.bluetoothClass?.majorDeviceClass == BluetoothClass.Device.Major.COMPUTER
            }
            ?.sortedBy {
                it.name ?:""
            }
            ?:emptyList()

    //指定のホストへの接続(切り替え)処理
    fun connectTo(device: BluetoothDevice) {
        val hid = bluetoothHidDevice ?: return
        val current = connectedHost
        //現在すでにホストに接続されていて，それが依頼されたホストでなければ接続解除してから接続
        if (current != null && current != device){
            hid.disconnect(current)
        }
        hid.connect(device)
    }

    // タッチ処理をBluetoothの応答待ちで止めず、移動・クリック・キーの順序を保つ。
    private val inputDispatcher = Dispatchers.IO.limitedParallelism(1)

    private val pendingMoves = PendingMoves()

    private fun enqueueInput(send: (BluetoothHidDevice, BluetoothDevice) -> Unit) {
        // クリック・キー・スクロールをまたいで移動量を合算しない。
        pendingMoves.seal()
        dispatchInput(send)
    }

    private fun dispatchInput(send: (BluetoothHidDevice, BluetoothDevice) -> Unit) {
        val hid = bluetoothHidDevice ?: return
        val host = connectedHost ?: return
        serviceScope.launch(inputDispatcher) {
            if (hid === bluetoothHidDevice && host == connectedHost) send(hid, host)
        }
    }

    fun sendKey(keycode: Int) = enqueueInput { hid, host ->
        //キー押下レポートを送信
        hid.sendReport(
            host,
            HidReportDescriptor.ID_KEYBOARD,
            HidReports.keyPress(keycode)
        )
        //キー解放レポートを送信
        hid.sendReport(
            host,
            HidReportDescriptor.ID_KEYBOARD,
            HidReports.keyRelease()
        )
    }

    // -----HidService内部処理-----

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

    // -----アクティビティとのバインド-----

    //Binderクラスを継承するインナークラスをつくる(ここからHidServiceのメソッドにアクセス可能)
    inner class LocalBinder : Binder() {
        fun getService() : HidService = this@HidService
    }

    //通知チャネル等の定義
    companion object {
        private const val CHANNEL_ID = "hid_service"
        private const val NOTIFICATION_ID = 1
    }

    fun sendMouseMove(dx: Int, dy: Int) {
        if (connectedHost == null || bluetoothHidDevice == null) return
        val batch = pendingMoves.add(dx, dy) ?: return
        dispatchInput { hid, host ->
            pendingMoves.seal(batch)
            sendMovement(hid, host, batch.x, batch.y)
        }
    }

    private fun sendMovement(hid: BluetoothHidDevice, host: BluetoothDevice, dx: Int, dy: Int) {
        var x = dx
        var y = dy
        while (x != 0 || y != 0) {
            val parts = (maxOf(kotlin.math.abs(x), kotlin.math.abs(y)) + 126) / 127
            val report = HidReports.mouseMove(x / parts, y / parts)
            if (!hid.sendReport(host, HidReportDescriptor.ID_MOUSE, report)) return
            x -= x / parts
            y -= y / parts
        }
    }

    fun sendLeftClick() = sendClick(HidReports.leftPress())

    fun sendRightClick() = sendClick(HidReports.rightPress())

    private fun sendClick(press: ByteArray) = enqueueInput { hid, host ->
        hid.sendReport(host, HidReportDescriptor.ID_MOUSE, press)
        hid.sendReport(host, HidReportDescriptor.ID_MOUSE, HidReports.mouseMove(0, 0))
    }

    fun sendWheel(horizontal: Int, vertical: Int, zoom: Boolean) = enqueueInput { hid, host ->
        val keyboard = HidReportDescriptor.ID_KEYBOARD
        if (zoom) {
            val ctrl = HidReports.ctrlPress()
            if (!hid.sendReport(host, keyboard, ctrl)) return@enqueueInput
        }
        try {
            hid.sendReport(host, HidReportDescriptor.ID_SCROLL, HidReports.scroll(vertical, horizontal))
        } finally {
            if (zoom) hid.sendReport(host, keyboard, HidReports.keyRelease())
        }
    }
}

// 送信開始前の連続移動だけをまとめる。Bluetooth送信中はロックを保持しない。
internal class PendingMoves {
    class Batch(var x: Int, var y: Int)

    private var pending: Batch? = null

    @Synchronized
    fun add(dx: Int, dy: Int): Batch? {
        val current = pending
        if (current == null) return Batch(dx, dy).also { pending = it }
        current.x += dx
        current.y += dy
        return null
    }

    @Synchronized
    fun seal(batch: Batch? = null) {
        if (batch == null || pending === batch) pending = null
    }
}
