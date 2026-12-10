package com.minehub.minecraftmanager.admin.instance.application.service;

import com.minehub.minecraftmanager.admin.instance.interfaces.vo.InstanceLogVO;
import org.springframework.stereotype.Service;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.function.Consumer;

/**
 * 逐行读取实例进程的实时输出
 *
 * @author 超超热爱生活
 * @since 1.0.0
 */

@Service
public class InstanceLogService {

    /**
     * 阻塞读取输出流直到结束, 完成后关闭输出流
     *
     * @param instanceId    实例 ID
     * @param stream        输出流类型, stdout 或 stderr
     * @param output        进程输出流, 同一输出流只能由一个读取任务消费
     * @param consumer      日志行处理方法
     * @throws IOException  读取输出流失败
     */
    public void read(String instanceId, String stream, InputStream output, Consumer<InstanceLogVO> consumer) throws IOException {
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(output, StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) consumer.accept(new InstanceLogVO(instanceId, stream, line));
        }
    }
}
