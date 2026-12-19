package com.bitrice.sumapo.calc

import com.bitrice.sumapo.pointer.DisplacementConverter
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.PI
import kotlin.math.abs

class RotationMathTest {

    private fun assertVector(expected: ThreeDimVector, actual: ThreeDimVector) {
        assertEquals(expected.x, actual.x, 1e-9)
        assertEquals(expected.y, actual.y, 1e-9)
        assertEquals(expected.z, actual.z, 1e-9)
    }

    @Test
    fun `外積は右手系の順に回る`() {
        val x = ThreeDimVector.UNIT_X
        val y = ThreeDimVector.UNIT_Y
        val z = ThreeDimVector.UNIT_Z
        assertVector(z, x.cross(y))
        assertVector(x, y.cross(z))
        assertVector(y, z.cross(x))
        assertVector(ThreeDimVector(-3.0, 6.0, -3.0), ThreeDimVector(1.0, 2.0, 3.0).cross(ThreeDimVector(4.0, 5.0, 6.0)))
    }

    @Test
    fun `同じ軸の回転を2回合成すると角度が足される`() {
        val quarter = Quaternion.fromRotationVector(ThreeDimVector.UNIT_Z * (PI / 2))
        val half = (quarter * quarter).normalized()
        // Z 軸まわりに 180° 回すと X は -X になる
        assertVector(-ThreeDimVector.UNIT_X, half.rotate(ThreeDimVector.UNIT_X))
    }

    @Test
    fun `違う軸の回転の合成は順番どおりに効く`() {
        val aboutX = Quaternion.fromRotationVector(ThreeDimVector.UNIT_X * (PI / 2))
        val aboutZ = Quaternion.fromRotationVector(ThreeDimVector.UNIT_Z * (PI / 2))
        // 先に Z（右側），次に X（左側）で回す：Y → -X → -X
        assertVector(-ThreeDimVector.UNIT_X, (aboutX * aboutZ).rotate(ThreeDimVector.UNIT_Y))
        // 先に X，次に Z：Y → Z → Z
        assertVector(ThreeDimVector.UNIT_Z, (aboutZ * aboutX).rotate(ThreeDimVector.UNIT_Y))
    }

    @Test
    fun `スマホの上端を左に振るとカーソルは左に動く`() {
        val converter = DisplacementConverter(sensitivityX = 1f, sensitivityY = 1f)
        val omega = ThreeDimVector(0.0, 0.0, 1.0) // 画面に垂直な軸まわり（反時計回り）
        val turned = Quaternion.fromRotationVector(omega * 0.01)
        val d = converter.mapRotation(Quaternion.IDENTITY, turned, omega)
        assertEquals(-0.01, d.dx.toDouble(), 1e-6)
        assertTrue(abs(d.dy) < 1e-6)
    }

    @Test
    fun `スマホの上端を持ち上げるとカーソルは上に動く`() {
        val converter = DisplacementConverter(sensitivityX = 1f, sensitivityY = 1f)
        val omega = ThreeDimVector(1.0, 0.0, 0.0) // 横の軸まわり（上端が画面の表側へ）
        val tilted = Quaternion.fromRotationVector(omega * 0.01)
        val d = converter.mapRotation(Quaternion.IDENTITY, tilted, omega)
        assertTrue(abs(d.dx) < 1e-6)
        // HID の Y は下向きが正なので，上に動くときは負
        assertEquals(-0.01, d.dy.toDouble(), 1e-6)
    }
}
