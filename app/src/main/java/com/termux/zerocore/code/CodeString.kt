package com.termux.zerocore.code


/**
 *
 * 管理命令类
 *
 */

public object CodeString {



    public val contentSSH = " { command -v ssh >/dev/null || pkg install openssh -y >/dev/null 2>&1; } && { command -v sshpass >/dev/null || pkg install sshpass -y >/dev/null 2>&1; } \n"


}
