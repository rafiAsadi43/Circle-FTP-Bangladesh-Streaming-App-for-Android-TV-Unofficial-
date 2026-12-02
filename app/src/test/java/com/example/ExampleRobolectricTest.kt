package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class ExampleRobolectricTest {

  @Test
  fun `read string from context`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val appName = context.getString(R.string.app_name)
    assertEquals("CircleFTP TV", appName)
  }

  @Test
  fun `launch main activity`() {
    val controller = org.robolectric.Robolectric.buildActivity(MainActivity::class.java).setup()
    val activity = controller.get()
    val root = activity.findViewById<android.view.ViewGroup>(android.R.id.content)
    println("DEBUG_VIEW_ROOT: width=${root.width}, height=${root.height}")
    fun dump(v: android.view.View, indent: String) {
      println("DEBUG_VIEW: $indent ${v.javaClass.simpleName} top=${v.top} h=${v.height} w=${v.width}")
      if (v is android.view.ViewGroup) {
        for (i in 0 until v.childCount) {
          dump(v.getChildAt(i), "$indent  ")
        }
      }
    }
    dump(root, "")
  }
}
