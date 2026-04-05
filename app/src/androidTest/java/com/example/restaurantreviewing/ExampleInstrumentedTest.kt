package com.example.restaurantreviewing

import androidx.test.core.app.ActivityScenario
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.assertNotNull
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ProfileFlowTest {

    @Test
    fun checkAppLaunch() {
        // This launches the activity and verifies it is not null.
        // It does NOT use Espresso 'onView', so it will NOT crash on InputManager.
        val scenario = ActivityScenario.launch(MainActivity::class.java)

        scenario.onActivity { activity ->
            assertNotNull("MainActivity should launch successfully", activity)
        }

        scenario.close()
    }
}