package com.bitrice.sumapo.pointer

import com.bitrice.sumapo.calc.ThreeDimVector // 3次元ベクトルの演算用
import com.bitrice.sumapo.calc.Quaternion //

import kotlin.math.atan2
/* 回転行列を2次元の直交座標系に落とし込む */
class DisplacementConverter (
    private val sensitivityX: Float = 500f,
    private val sensitivityY: Float = 500f,
    private val deadZone: Float = 0.01f
) {
    private val topDevice = ThreeDimVector.UNIT_Y
    private val dirAbove = ThreeDimVector.UNIT_Z
    fun mapRotation(
        previousPosition: Quaternion,
        currentPosition: Quaternion,
        correctedAngularVelocity: ThreeDimVector
    ): DisplacementMapper {
        // 静止しているときの微小振動を無視する
        if (correctedAngularVelocity.norm() < deadZone) return DisplacementMapper.ZERO
        val previousDirection = previousPosition.rotate(topDevice).normalized()
        val currentDirection = currentPosition.rotate(topDevice).normalized()
        val rightVector = previousDirection.cross(dirAbove)
        if (rightVector.norm() < 0.15) {
            return DisplacementMapper.ZERO
        }
        val right = rightVector.normalized()
        val up = right.cross(previousDirection).normalized()
        val forwardComponent = currentDirection.dot(previousDirection)
        val horizontalAngle = atan2(
            currentDirection.dot(right),
            forwardComponent
        )
        val verticalAngle = atan2(
            currentDirection.dot(up),
            forwardComponent
        )

        return DisplacementMapper(
            dx = (horizontalAngle * sensitivityX).toFloat(),
            dy = (-verticalAngle * sensitivityY).toFloat()
        )
    }
}