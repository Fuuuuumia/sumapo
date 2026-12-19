package com.bitrice.sumapo.hid

//object→インスタンスが1つしか存在できないクラス(初回使用時に生成)
object HidReportDescriptor {
    //マウス用のレポートID
    const val ID_MOUSE: Int = 1
    //キーボード用のレポートID
    const val ID_KEYBOARD: Int = 2

    const val ID_SCROLL: Int = 3

    //バイト列でディスクリプタを宣言
    val DESCRIPTOR: ByteArray = intArrayOf(
        //ディスクリプタの意味
        // 各業の構造 → <Tag(4bits)><Type(2bits)><Size(2bits)>,<Data(1B)>
        //0x05 → 0000 01 01 → タグ0 タイプ1 サイズ1(B)

        // MOUSE (REPORT 1) DESCRIPTOR
        0x05, 0x01,       // 汎用デスクトップ
        0x09, 0x02,       // マウス
        0xA1, 0x01,       // Application Collection開始
        0x85, ID_MOUSE,   // レポートID

        0x09, 0x01,       // ポインター
        0xA1, 0x00,       // Physical Collection開始

        // マウスボタン
        0x05, 0x09,       // Button
        0x19, 0x01,       // ボタン1から
        0x29, 0x03,       // ボタン3まで
        0x15, 0x00,       // 最小値0
        0x25, 0x01,       // 最大値1
        0x75, 0x01,       // 1bit
        0x95, 0x03,       // 3個
        0x81, 0x02,       // 入力

        // 余った5bit
        0x75, 0x05,
        0x95, 0x01,
        0x81, 0x03,

        // X・Y方向の移動量
        0x05, 0x01,       // 汎用デスクトップ
        0x09, 0x30,       // dX
        0x09, 0x31,       // dY
        0x15, 0x81,       // 最小値 -127
        0x25, 0x7F,       // 最大値 +127
        0x75, 0x08,       // 8bit
        0x95, 0x02,       // 2個
        0x81, 0x06,       // 入力・相対座標

        // 移動・クリックの3バイトを維持し、縦横スクロールは別IDで送る。
        0x85, ID_SCROLL,
        0x09, 0x38,       // Wheel
        0x95, 0x01,
        0x81, 0x06,
        0x05, 0x0C,       // Consumer
        0x0A, 0x38, 0x02, // AC Pan
        0x81, 0x06,
        0x81, 0x03,       // 1バイトのパディング

        0xC0,             // Physical Collection終了
        0xC0,             // Application Collection終了


        //KEYBOARD(REPORT 2 ) DESCRIPTOR
        0x05, 0x01, //機器情報 汎用デスクトップ(一般入力機器)
        0x09, 0x06, //次のデータは キーボード
        0xA1, 0x01, //グループ開始 機器
        0x85, ID_KEYBOARD, //以下，レポート番号は ID_KEYBOARD

        //-----修飾キー情報(全キー同時押し可)-----
        0x05, 0x07, //以下，種別は キーボードのキー
        0x19, 0xE0, //Shift等特殊キーはじめ↓
        0x29, 0xE7, //Shift等特殊キーおわり↑
        0x15, 0x00, //レポートの各データが取る値の最小値は 0
        0x25, 0x01, //レポートの各データが取る値の最大値は 1
        0x75, 0x01, //レポートのサイズは 1bit
        0x95, 0x08, //レポートの数は 8個 ← 同時押しする可能性が高いので，(Ctrl+Shift+Escなど)専用のビットを与える
        0x81, 0x02, //上の情報を入力としてセット

        //-----予約(常に0を送信)-----
        0x75, 0x08, //レポートのサイズは 8bit
        0x95, 0x01, //レポートの数は 1個
        0x81, 0x01, //上の情報を入力としてセット

        //-----一般キー情報(6キー同時入力可)-----
        0x19, 0x00, //使用するキー 0から
        0x29, 0x65, //使用するキー 101まで ←A-Z0-9,Enter,Esc, F1-F12等が含まれる)
        0x15, 0x00, //レポートの各データが取る値の最小値は 0
        0x25, 0x65, //レポートの各データが取る値の最大値は 101     ←押下したキーはどれか，を送信する
        0x75, 0x08, //レポートのサイズは 8bit
        0x95, 0x06, //レポートの数は 6個  ←6キーまで同時押し可能
        0x81, 0x00, //上の情報を入力としてセット
        0xC0 //グループ終了
    ).map{//Int配列をByte配列に
        it.toByte()
    }.toByteArray()
}
