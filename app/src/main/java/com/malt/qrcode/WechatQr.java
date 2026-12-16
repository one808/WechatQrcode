package com.malt.qrcode;

import android.content.Context;

import org.opencv.wechat_qrcode.WeChatQRCode;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Enumeration;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

/**
 * @author by maliang on 2021/5/13 13:23
 * #First Created Time:
 * #包名：com.malt.qrcode
 * class description:初始化WeChatQRCode
 */
public class WechatQr {
    public static WeChatQRCode init(Context context) {
        File appFilesDir = context.getFilesDir();
        File modelArchive = new File(appFilesDir, "qr_module.zip");
        copyAssetsOne(context, "qr_module.zip", modelArchive.getAbsolutePath());
        unZip(modelArchive, appFilesDir.getAbsolutePath());

        File modelDir = new File(appFilesDir, "qr_module");
        return new WeChatQRCode(
                new File(modelDir, "detect_prototxt").getAbsolutePath(),
                new File(modelDir, "detect_caffemodel").getAbsolutePath(),
                new File(modelDir, "sr_prototxt").getAbsolutePath(),
                new File(modelDir, "sr_caffemodel").getAbsolutePath());
    }


    /**
     * 解压文件
     *
     * @param srcFile     源文件
     * @param destDirPath 路径
     * @throws RuntimeException e
     */
    public static void unZip(File srcFile, String destDirPath) throws RuntimeException {
        long start = System.currentTimeMillis();
        // 判断源文件是否存在
        if (!srcFile.exists()) {
            throw new RuntimeException(srcFile.getPath() + "所指文件不存在");
        }
        // 开始解压
        try (ZipFile zipFile = new ZipFile(srcFile)) {
            Enumeration<? extends ZipEntry> entries = zipFile.entries();
            while (entries.hasMoreElements()) {
                ZipEntry entry = entries.nextElement();
                File targetFile = new File(destDirPath, entry.getName());
                if (entry.isDirectory()) {
                    if (!targetFile.isDirectory() && !targetFile.mkdirs()) {
                        throw new IOException("Unable to create directory: " + targetFile);
                    }
                    continue;
                }

                File parent = targetFile.getParentFile();
                if (!parent.isDirectory() && !parent.mkdirs()) {
                    throw new IOException("Unable to create directory: " + parent);
                }
                try (InputStream input = zipFile.getInputStream(entry);
                     FileOutputStream output = new FileOutputStream(targetFile)) {
                    byte[] buffer = new byte[8192];
                    int length;
                    while ((length = input.read(buffer)) != -1) {
                        output.write(buffer, 0, length);
                    }
                }
            }
            long end = System.currentTimeMillis();
            System.out.println("解压完成，耗时：" + (end - start) + " ms");
        } catch (IOException e) {
            throw new IllegalStateException("Unable to extract QR model archive: " + srcFile, e);
        }

    }

    /**
     * 复制asset文件到指定目录
     *
     * @param oldPath asset下的路径
     * @param newPath destination path
     */
    public static void copyAssetsOne(Context context, String oldPath, String newPath) {
        File targetFile = new File(newPath);
        try (InputStream input = context.getAssets().open(oldPath);
             FileOutputStream output = new FileOutputStream(targetFile)) {
            byte[] buffer = new byte[8192];
            int length;
            while ((length = input.read(buffer)) != -1) {
                output.write(buffer, 0, length);
            }
        } catch (IOException e) {
            throw new IllegalStateException("Unable to copy QR model archive to " + targetFile, e);
        }
    }
}
