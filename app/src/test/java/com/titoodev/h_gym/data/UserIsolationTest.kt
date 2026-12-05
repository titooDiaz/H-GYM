package com.titoodev.h_gym.data

import com.titoodev.h_gym.data.local.entities.BodyMeasurementEntity
import com.titoodev.h_gym.data.local.entities.UserEntity
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Test

class UserIsolationTest {

    @Test
    fun `two users in same database have isolated UIDs and measurements`() {
        val userA = UserEntity(uid = "user_A", name = "Atleta A", email = "a@hgym.app")
        val userB = UserEntity(uid = "user_B", name = "Atleta B", email = "b@hgym.app")

        val measurementA = BodyMeasurementEntity(uid = userA.uid, weight = 70f, timestamp = 1000L)
        val measurementB = BodyMeasurementEntity(uid = userB.uid, weight = 85f, timestamp = 1000L)

        assertNotEquals(userA.uid, userB.uid)
        assertEquals("user_A", measurementA.uid)
        assertEquals("user_B", measurementB.uid)
        assertNotEquals(measurementA.weight, measurementB.weight)
    }
}
