package com.termux.zerocore.code


/**
 *
 * 管理命令类
 *
 */

public object CodeString {


    public val runsmsChomdSh: String = "cd .. && cd usr && cd bin && chmod 777 smsread && cd ~ \n"
    public val runPhoneChomdSh: String = "cd .. && cd usr && cd bin && chmod 777 readcontacts && cd ~ \n"
    public val runsmsInstallSh: String = "cd ~ && pkg update -y && pkg install vim -y \n"
    public val runstartSh: String = "cd ~ && cd ~ && cd .TermuxPlusZero_history && chmod 777 start_command.sh && cd ~ \n"

    public var runDocker = "pkg update && pkg install tsu wget -y && cd ~ && chmod 777 check-config.sh && sed -i '1s_.*_#!/data/data/com.termux/files/usr/bin/bash_' check-config.sh && sudo ./check-config.sh\n"
    public val contentSSH = " { command -v ssh >/dev/null || pkg install openssh -y >/dev/null 2>&1; } && { command -v sshpass >/dev/null || pkg install sshpass -y >/dev/null 2>&1; } \n"


}
