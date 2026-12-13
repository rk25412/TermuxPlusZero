package com.termux.zerocore.filetype

import android.content.Context
import android.graphics.Color
import android.os.Handler
import android.os.Looper
import android.system.ErrnoException
import android.system.Os
import android.system.OsConstants
import android.util.Log
import android.widget.EditText
import android.widget.FrameLayout
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.termux.R
import com.zp.z_file.listener.ZFileOperateListener
import java.io.File

/**
 * 自定义 ZFile 文件操作监听器
 * 修改重命名对话框：旧文件名显示为可编辑文本，光标置于末尾，方便用户直接修改
 * 重命名成功后自动刷新当前文件夹内容
 */
class MyZFileOperateListener : ZFileOperateListener() {

    override fun renameFile(
        filePath: String,
        context: Context,
        block: (Boolean, String) -> Unit
    ) {
        val oldName = File(filePath).name

        val editText = EditText(context).apply {
            setText(oldName)
            setSingleLine(true)
            maxLines = 1
            // 光标放在末尾，不清除旧名称
            post {
                val textLength = text?.length ?: 0
                if (textLength > 0) {
                    setSelection(textLength)
                }
            }
        }

        val container = FrameLayout(context).apply {
            val padding = (16 * context.resources.displayMetrics.density).toInt()
            setPadding(padding, padding / 2, padding, padding / 2)
            addView(editText, FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.WRAP_CONTENT
            ))
        }

        AlertDialog.Builder(context)
            .setTitle(R.string.file_rename_title)
            .setView(container)
            .setNegativeButton(android.R.string.cancel, null)
            .setPositiveButton(R.string.file_rename_confirm) { dialog, _ ->
                val newName = editText.text.toString().trim()
                if (newName.isEmpty()) {
                    block(false, context.getString(R.string.file_rename_empty))
                    return@setPositiveButton
                }
                if (newName == oldName) {
                    block(false, context.getString(R.string.file_rename_unchanged))
                    return@setPositiveButton
                }
                val parentDir = File(filePath).parentFile
                val newFile = File(parentDir, newName)
                if (newFile.exists()) {
                    block(false, context.getString(R.string.file_rename_exists))
                    return@setPositiveButton
                }
                val success = File(filePath).renameTo(newFile)
                block(success, if (success) newFile.absolutePath else filePath)
                
                // 重命名成功后刷新文件列表
                if (success) {
                    refreshFileList(context)
                }
                
                dialog.dismiss()
            }
            .show()
            .useWhiteButtons()
    }

    /**
     * The library deletes by passing an unquoted path to `rm -rf`, so a name containing a space
     * would delete other files. Delete here instead, and never follow symbolic links.
     */
    override fun deleteFile(filePath: String, context: Context, block: (Boolean) -> Unit) {
        val file = File(filePath)
        AlertDialog.Builder(context)
            .setTitle(R.string.file_delete_title)
            .setMessage(context.getString(R.string.file_delete_message, file.name))
            .setNegativeButton(android.R.string.cancel, null)
            .setPositiveButton(R.string.file_delete_confirm) { _, _ ->
                val progress = AlertDialog.Builder(context)
                    .setMessage(R.string.file_delete_progress)
                    .setCancelable(false)
                    .show()
                Thread {
                    val success = deleteWithoutFollowingLinks(file)
                    Handler(Looper.getMainLooper()).post {
                        try {
                            progress.dismiss()
                        } catch (e: IllegalArgumentException) {
                            // The activity was closed while deleting.
                        }
                        block(success)
                    }
                }.start()
            }
            .show()
            .useWhiteButtons()
    }

    /** The dialog theme draws black buttons on a dark background. */
    private fun AlertDialog.useWhiteButtons() {
        getButton(AlertDialog.BUTTON_NEGATIVE).setTextColor(Color.WHITE)
        getButton(AlertDialog.BUTTON_POSITIVE).setTextColor(Color.WHITE)
    }

    private fun deleteWithoutFollowingLinks(file: File): Boolean {
        val mode = try {
            Os.lstat(file.path).st_mode
        } catch (e: ErrnoException) {
            return e.errno == OsConstants.ENOENT
        }
        if (OsConstants.S_ISDIR(mode)) {
            val children = file.listFiles() ?: return false
            var allDeleted = true
            children.forEach { if (!deleteWithoutFollowingLinks(it)) allDeleted = false }
            if (!allDeleted) return false
        }
        return try {
            Os.remove(file.path)
            true
        } catch (e: ErrnoException) {
            Log.w("MyZFileOperateListener", "Could not delete ${file.path}", e)
            false
        }
    }

    /**
     * 通过反射调用 ZFileListFragment.observer(true) 刷新当前文件夹
     */
    private fun refreshFileList(context: Context) {
        try {
            val activity = context as? AppCompatActivity ?: return
            val fragment = activity.supportFragmentManager.findFragmentByTag("ZFileListFragment")
            if (fragment != null) {
                fragment.javaClass
                    .getMethod("observer", Boolean::class.java)
                    .invoke(fragment, true)
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}
