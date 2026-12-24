package com.humantype.keyboard.core

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.provider.Settings
import android.view.inputmethod.InputMethodManager

/** Reads HumanType's keyboard status and opens the system screens used to set it up. */
object KeyboardSetup {

    fun status(context: Context): KeyboardStatus {
        val manager = context.getSystemService(InputMethodManager::class.java)
            ?: return KeyboardStatus.NOT_ENABLED
        val isEnabled = manager.enabledInputMethodList.any { it.packageName == context.packageName }

        val currentId = Settings.Secure.getString(
            context.contentResolver,
            Settings.Secure.DEFAULT_INPUT_METHOD,
        )
        val isSelected = currentId
            ?.let { ComponentName.unflattenFromString(it)?.packageName } == context.packageName

        return KeyboardStatus.from(isEnabled = isEnabled, isSelected = isSelected)
    }

    /** Android's "Manage keyboards" screen, where HumanType can be switched on. */
    fun openInputMethodSettings(context: Context) {
        val intent = Intent(Settings.ACTION_INPUT_METHOD_SETTINGS)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        runCatching { context.startActivity(intent) }
    }

    /** Android's "Choose keyboard" dialog. Only works while the app is in the foreground. */
    fun showInputMethodPicker(context: Context) {
        context.getSystemService(InputMethodManager::class.java)?.showInputMethodPicker()
    }
}
