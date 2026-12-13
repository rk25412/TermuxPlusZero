#!/data/data/com.termux/files/usr/bin/sh
echo "Installing filebrowser (amd)"
echo "Project page: https://github.com/filebrowser/filebrowser"
echo "It will start automatically after installation"
echo "Port: 19951"
echo "Installation starts in ten seconds"
sleep 10
echo "[*]Starting installation"

cd ~

cd .filebrowser

tar zxvf linux-amd64.tar.gz

rm linux-amd64.tar.gz

chmod 777 filebrowser



echo "Installation complete! Restart to run it"
sleep 2

