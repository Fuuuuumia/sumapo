package com.bitrice.sumapo.service

import android.os.IBinder

import androidx.core.app.NotificationCompat
import androidx.core.app.ServiceCompat

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service

import android.content.Intent
import android.content.pm.ServiceInfo


//Serviceクラスを継承するHidServiceクラス
class HidService : Service() {

    //onCreateをオーバーライド
    override fun onCreate() {
        super.onCreate()
        startAsForeground()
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
        super.onDestroy()
    }

    //スレッドのIDを返す
    override fun onBind(intent: Intent?): IBinder? = null

    //フォアグラウンドサービスの開始
    private fun startAsForeground(){
        val manager = getSystemService(NotificationManager::class.java)
        manager.createNotificationChannel(
            NotificationChannel(CHANNEL_ID, "HID接続", NotificationManager.IMPORTANCE_LOW)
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
}