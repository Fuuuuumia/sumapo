package com.bitrice.sumapo

import android.os.Bundle
import android.os.Build

import android.Manifest

import androidx.core.content.ContextCompat

import android.view.KeyEvent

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

import android.widget.Toast

import com.bitrice.sumapo.input.VolumeKeyHandler
import com.bitrice.sumapo.ui.theme.SumapoTheme
import com.bitrice.sumapo.service.HidService

class MainActivity : ComponentActivity() {

    private val requestPermissionsDialogue = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ){
            permissions ->
        val connectGranted = permissions[Manifest.permission.BLUETOOTH_CONNECT] ?: true
        if (connectGranted){
            startHidService()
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
            startHidService()
        } else {//未許可のものがあるのでリクエスト
            requestPermissionsDialogue.launch(missing.toTypedArray())
        }
    }

    //HidServiceを起動
    private fun startHidService() {
        Toast.makeText(
            this,
            "権限ゲット＋HIDサービす起動",
            Toast.LENGTH_SHORT
        ).show()
        val intent = Intent(this, HidService::class.java)
        ContextCompat.startForegroundService(this,intent)

    }

    //キー押下時の挙動を登録
    private val volumeKeyHandler = VolumeKeyHandler(
        onNext = { Toast.makeText(this, "Next Slide", Toast.LENGTH_SHORT).show() },
        onPrev = { Toast.makeText(this, "Prev Slide", Toast.LENGTH_SHORT).show() },
    )

    //キー押下をVolumekeyHandlerに転送
    override fun onKeyDown(keyCode: Int, event: KeyEvent): Boolean =
        volumeKeyHandler.onKeyDown(keyCode, event)  || super.onKeyDown(keyCode, event)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SumapoTheme {
                Scaffold(
                    modifier = Modifier.fillMaxSize()) { innerPadding ->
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