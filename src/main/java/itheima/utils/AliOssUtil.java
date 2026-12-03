package itheima.utils;

import com.aliyun.oss.ClientException;
import com.aliyun.oss.OSS;
import com.aliyun.oss.OSSClientBuilder;
import com.aliyun.oss.OSSException;
import com.aliyun.oss.model.PutObjectRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.InputStream;
import java.net.URI;

/**
 * 阿里云 OSS 上传工具。
 *
 * <p>访问凭证从环境变量 OSS_ACCESS_KEY_ID / OSS_ACCESS_KEY_SECRET 读取，
 * 请勿在源码中硬编码任何密钥。</p>
 */
public class AliOssUtil {

    private static final Logger log = LoggerFactory.getLogger(AliOssUtil.class);

    /** Endpoint 以华北 2（北京）为例，可通过环境变量覆盖。 */
    private static final String ENDPOINT = System.getenv().getOrDefault(
            "OSS_ENDPOINT", "https://oss-cn-beijing.aliyuncs.com");

    private static final String ACCESS_KEY_ID = System.getenv("OSS_ACCESS_KEY_ID");
    private static final String ACCESS_KEY_SECRET = System.getenv("OSS_ACCESS_KEY_SECRET");

    /** Bucket 名称，例如 examplebucket。 */
    private static final String BUCKET_NAME = System.getenv().getOrDefault(
            "OSS_BUCKET", "big-event");

    public static String uploadFile(String objectName, InputStream in) throws Exception {
        if (ACCESS_KEY_ID == null || ACCESS_KEY_ID.isEmpty()
                || ACCESS_KEY_SECRET == null || ACCESS_KEY_SECRET.isEmpty()) {
            throw new IllegalStateException(
                    "未配置 OSS 访问凭证，请设置环境变量 OSS_ACCESS_KEY_ID 与 OSS_ACCESS_KEY_SECRET");
        }

        OSS ossClient = new OSSClientBuilder().build(ENDPOINT, ACCESS_KEY_ID, ACCESS_KEY_SECRET);
        try {
            PutObjectRequest putObjectRequest = new PutObjectRequest(BUCKET_NAME, objectName, in);
            ossClient.putObject(putObjectRequest);
            return "https://" + BUCKET_NAME + "." + URI.create(ENDPOINT).getHost() + "/" + objectName;
        } catch (OSSException e) {
            log.error("OSS upload failed, errorCode={}, requestId={}",
                    e.getErrorCode(), e.getRequestId(), e);
            throw e;
        } catch (ClientException e) {
            log.error("OSS upload failed", e);
            throw e;
        } finally {
            ossClient.shutdown();
        }
    }
}
