package com.termux.zerocore.utils

import android.content.Context
import android.os.Environment
import android.system.Os
import android.widget.Toast
import com.example.xh_lib.utils.LogUtils
import com.example.xh_lib.utils.UUtils
import com.google.gson.Gson
import com.termux.R
import com.termux.zerocore.clipboard.ClipboardRepository
import com.termux.zerocore.clipboard.ClipboardPreview
import com.termux.zerocore.bean.CreateSystemBean
import com.termux.zerocore.bean.MinLBean
import com.termux.zerocore.bean.MinLBean.DataNum
import com.termux.zerocore.command.ZtCommandDefHelper
import com.termux.zerocore.ftp.utils.UserSetManage
import java.io.*
import java.nio.file.Files
import java.nio.file.StandardCopyOption
import java.text.DecimalFormat
import java.text.SimpleDateFormat
import java.util.*
import kotlin.collections.ArrayList

object FileIOUtils {

    public const val COMMEND_KEY = "commi22"
    public const val COMMEND_DEF = "def"

    public const val TAG = "FileIOUtils"

    //环境

    public fun getConfigFilePath(): String {
        return XinhaoStoragePath.getConfigDir(UUtils.getContext()).absolutePath + "/"
    }
    //网站默认地址
    public const val HTML_PATH = "/ztlink/html"
    public const val XINHAO_PATH = "/ztlink/TermuxPlusZero"
    public const val HTML_ZT_LINK_PATH = "/ztlink"




    public fun commendSave(nameString:String, commitString:String, isChecked:Boolean) {
        ZtCommandDefHelper.addCommandSimple(nameString, commitString, isChecked)
        UUtils.showMsg(UUtils.getString(R.string.添加成功))
    }

    // 历史列表走分页查询
    fun getClipBoardData(before: Long?, callback: (Result<List<ClipboardPreview>>) -> Unit) =
        ClipboardRepository.get(UUtils.getContext()).page(before, callback)

    // 要粘贴时才读完整内容
    fun getClipBoardContent(id: Long, callback: (Result<String?>) -> Unit) =
        ClipboardRepository.get(UUtils.getContext()).content(id, callback)

    // 清空和删除都放到后台做
    fun clearClipBoardString(callback: (Result<Boolean>) -> Unit) =
        ClipboardRepository.get(UUtils.getContext()).clear(callback)

    fun deleteClipBoardString(id: Long, callback: (Result<Int>) -> Unit) =
        ClipboardRepository.get(UUtils.getContext()).delete(id, callback)

    // 新复制只交给仓库排队保存
    fun setClipBoardString(value: String) =
        ClipboardRepository.get(UUtils.getContext()).capture(value)

    private fun isEmpty(text:String?) :Boolean{
        return text == null || text.isEmpty() || text == COMMEND_DEF
    }


    public fun getLengthToMb(mFile: File): String? {
        return formatFileSize(mFile.length())
    }

    public fun getExtension(mFile: File): String {
        val fileName = mFile.name
        val contains = mFile.name.contains(".")
        var extension = ""
        if (contains) {
            val i: Int = fileName.lastIndexOf('.')
            if (i > 0) {
                return fileName.substring(i + 1)
            } else {
                return "N/A"
            }
        } else {
            return "N/A"
        }
    }

    fun formatFileSize(fileS: Long): String? {
        val df = DecimalFormat("#.00")
        var fileSizeString = ""
        val wrongSize = "0B"
        if (fileS == 0L) {
            return wrongSize
        }
        fileSizeString = if (fileS < 1024) {
            df.format(fileS.toDouble()) + "B"
        } else if (fileS < 1048576) {
            df.format(fileS.toDouble() / 1024) + "KB"
        } else if (fileS < 1073741824) {
            df.format(fileS.toDouble() / 1048576) + "MB"
        } else {
            df.format(fileS.toDouble() / 1073741824) + "GB"
        }
        LogUtils.d(TAG, "formatFileSize fileS:$fileS")
        return fileSizeString
    }

    public fun getHomePath(mContext: Context): String {
        return mContext.filesDir.absolutePath + "/home/"
    }

    public fun getStoragePath(mContext: Context): String {
        return mContext.filesDir.absolutePath + "/home/storage"
    }
    public fun getTermuxPathFile(mContext: Context): File {
        return File("/data/data/com.termux/")
    }

    public fun isStoragePath(mContext: Context): Boolean {
        return File(getStoragePath(mContext)).exists()
    }

    public fun getFilePath(): String {
        return UUtils.getContext().filesDir.absolutePath
    }

    public fun getXinHaoDataPathFile(): File {
        return XinhaoStoragePath.getDataDir(UUtils.getContext())
    }

    public fun getSdcardPath(): String {
        return Environment.getExternalStorageDirectory().absolutePath
    }

    public fun getBinPath(mContext: Context): String {
        return mContext.filesDir.absolutePath + "/usr/bin/"
    }

    public fun getTimeFileName(name: String): String {
        val simpleDateFormat = SimpleDateFormat("yyyy_MM_dd_HH_mm_ss")
        return "${simpleDateFormat.format(Date().time)}$name"
    }

    public fun isBinFileExists(fileName: String): Boolean {
        val binPath = getBinPath(UUtils.getContext())
        val file = File(binPath, fileName)
        LogUtils.d(TAG, "isBinFileExists file path: ${file.absolutePath}")
        if (file.exists()) {
            return true
        }
        return false
    }

    public fun createSystem(mContext: Context, name: String): File? {
        return com.termux.zerocore.activity.utils.CreateSystemUtils.createContainerReturningDir(name)
    }

    @Deprecated("Use CreateSystemUtils", ReplaceWith("CreateSystemUtils"))
    public fun getMax(number: ArrayList<Int>): Int {
        var temp = number[0]
        for (i in number.indices) {
            if (number[i] > temp) {
                temp = number[i]
            }
        }
        return temp
    }

    public fun isPacketFormat(name: String): Boolean {
        return name.endsWith("tar.gz") || name.endsWith("tar.bz2") || name.endsWith("tar.xz")
    }

    public fun isXinhaoLinkPath(mContext: Context): Boolean {
        return File(getXinhaoLinkPath(mContext)).exists()
    }

    public fun getXinhaoLinkPath(mContext: Context): String {
        return mContext.filesDir.absolutePath + "/home/TermuxPlusZeroLink"
    }

    public fun createXinhaoPath(mContext: Context): Boolean {
        return File(getXinhaoLinkPath(mContext)).mkdirs()
    }

    public fun getLogPath(): String {
        return XinhaoStoragePath.getLogDir(UUtils.getContext()).absolutePath
    }

    public fun isLogPath(): Boolean {
        return File(getLogPath()).exists()
    }

    public fun createLogPath(): Boolean {
        return File(getLogPath()).mkdirs()
    }

    public fun getHtmlPath(): String {
        val file = File(getHomePath(UUtils.getContext()), "/.html/index")
        LogUtils.d(TAG, "getHtmlPath path is:" + file.absolutePath)
        if (!file.exists()) {
            file.mkdirs()
        }
        return file.absolutePath
    }

    public fun getAndroidDataHome(context: Context): File? {
        return context.getExternalFilesDir(null)
    }

    public fun getAndroidDataHomeChildPath(context: Context, path: String): File {
        return XinhaoStoragePath.getChild(context, path)
    }


    public fun createWebConfig() {
        val fileZtLinkPATH = File(getHomePath(UUtils.getContext()), HTML_ZT_LINK_PATH)
        val fileHtmlPATH = File(getHomePath(UUtils.getContext()), HTML_PATH)
        val fileXinHaoPATH = File(getHomePath(UUtils.getContext()), XINHAO_PATH)
        val webConfigDir = XinhaoStoragePath.getWebConfigDir(UUtils.getContext())
        val xinhaoRoot = XinhaoStoragePath.getRoot(UUtils.getContext())

        if (!fileZtLinkPATH.exists()) {
            fileZtLinkPATH.mkdirs()
        }
        if (!webConfigDir.exists()) {
            webConfigDir.mkdirs()
        }
        linkTo(webConfigDir, fileHtmlPATH)
        linkTo(xinhaoRoot, fileXinHaoPATH)
    }

    /** Points [link] at [target], replacing a link left over from another storage folder. */
    private fun linkTo(target: File, link: File) {
        try {
            val current = try { Os.readlink(link.absolutePath) } catch (e: Exception) { null }
            if (current == target.absolutePath) return
            if (current != null) link.delete()
            Os.symlink(target.absolutePath, link.absolutePath)
        } catch (e: Exception) {
            LogUtils.i(TAG, "createWebConfig link ${link.absolutePath} error: $e")
        }
    }

}
