package com.termux.zerocore.utils;

import android.util.Log;
import android.widget.Toast;

import com.example.xh_lib.utils.UUtils;
import com.termux.zerocore.activity.utils.CreateSystemUtils;
import com.termux.zerocore.dialog.MyDialog;
import com.termux.zerocore.fragment.RestoreFragment;

import java.io.File;



public class QZUtils {

    private File mFile = new File("/data/data/com.termux/");
    private File createFile;

    public void main(MyDialog myDialog, String systemName, File tarFle, RestoreFragment restoreFragment) {

        new Thread(new Runnable() {
            @Override
            public void run() {

                Log.e("系统:", "run: " + tarFle.getName());

                try {
                    Thread.sleep(1000);
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }

                UUtils.getHandler().post(new Runnable() {
                    @Override
                    public void run() {
                        myDialog.getDialog_pro().setText("Backup found");
                        myDialog.getDialog_pro_prog().setProgress(15);
                    }
                });

                //搜索系统


                try {
                    Thread.sleep(200);
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }


                UUtils.getHandler().post(new Runnable() {
                    @Override
                    public void run() {
                        myDialog.getDialog_pro().setText("Creating a new container…");
                        myDialog.getDialog_pro_prog().setProgress(25);
                    }
                });


             /*   UUtils.getHandler().post(new Runnable() {
                    @Override
                    public void run() {
                        com.termux.zerocore.utils.SingletonCommunicationUtils.getInstance().getmSingletonCommunicationListener().sendTextToTerminal("termux-setup-storage \n");
                    }
                });*/

                if (!(new File("/data/data/com.termux/files/home/storage").exists())) {


                    UUtils.getHandler().post(new Runnable() {
                        @Override
                        public void run() {
                            Toast.makeText(UUtils.getContext(), "The storage folder was not found. Please create it manually", Toast.LENGTH_SHORT).show();

                            myDialog.dismiss();
                            com.termux.zerocore.utils.SingletonCommunicationUtils.getInstance().getmSingletonCommunicationListener().sendTextToTerminal("termux-setup-storage");
                            restoreFragment.getActivity().finish();
                        }
                    });
                    return;
                }

                //创建新的系统盘
                createSystem(systemName);

                if (createFile == null) {
                    UUtils.getHandler().post(new Runnable() {
                        @Override
                        public void run() {
                            Toast.makeText(UUtils.getContext(), "Could not create the container. Please restore manually", Toast.LENGTH_SHORT).show();
                        }
                    });
                }

                Log.e("系统:", "run: " + createFile.getAbsolutePath());

                try {
                    Thread.sleep(1500);
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }

                UUtils.getHandler().post(new Runnable() {
                    @Override
                    public void run() {
                        myDialog.getDialog_pro().setText("New container created");
                        myDialog.getDialog_pro_prog().setProgress(45);
                    }
                });

                try {
                    Thread.sleep(1500);
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }

                UUtils.getHandler().post(new Runnable() {
                    @Override
                    public void run() {
                        myDialog.getDialog_pro().setText("Finishing up…");
                        myDialog.getDialog_pro_prog().setProgress(75);
                    }
                });


                try {
                    Thread.sleep(1000);
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }

                UUtils.getHandler().post(new Runnable() {
                    @Override
                    public void run() {
                        myDialog.getDialog_pro().setText("Restore starts in 3 seconds");
                        myDialog.getDialog_pro_prog().setProgress(100);
                    }
                });


                try {
                    Thread.sleep(3000);
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }

                UUtils.getHandler().post(new Runnable() {
                    @Override
                    public void run() {
                        myDialog.dismiss();
                        Toast.makeText(UUtils.getContext(), "Restore started", Toast.LENGTH_SHORT).show();

                        com.termux.zerocore.utils.SingletonCommunicationUtils.getInstance().getmSingletonCommunicationListener().sendTextToTerminal("echo \"---- Restore started ----\" \n");

                        com.termux.zerocore.utils.SingletonCommunicationUtils.getInstance().getmSingletonCommunicationListener().sendTextToTerminal(
                            com.termux.zerocore.data.CommendShellData.getShellRestore(
                                com.termux.zerocore.data.CommendShellData.SHELL_TAR_RESTORE_GZ,
                                tarFle,
                                createFile));
                        //com.termux.zerocore.utils.SingletonCommunicationUtils.getInstance().getmSingletonCommunicationListener().sendTextToTerminal("tar -xzvf./storage/shared/TermuxPlusZero/data/" + tarFle.getName() + "  -C ../../" + createFile.getName() + " && mv ../../" + createFile.getName() + "/data/data/com.termux/files/home ../../" + createFile.getName() +" && "+ "mv ../../" + createFile.getName() + "/data/data/com.termux/files/usr ../../" + createFile.getName()+" && rm -rf ../../"+createFile.getName()+"/data && echo \"系统恢复完成,请在切换系统，切换您的系统\" \n");

                        try {
                            restoreFragment.getActivity().finish();
                        }catch (Exception e){
                            Toast.makeText(UUtils.getContext(), "A minor warning occurred. You can ignore it", Toast.LENGTH_SHORT).show();
                        }
                    }
                });

            }
        }).start();

    }


    //创建
    private void createSystem(String name) {
        createFile = CreateSystemUtils.createContainerReturningDir(name);
    }
}
