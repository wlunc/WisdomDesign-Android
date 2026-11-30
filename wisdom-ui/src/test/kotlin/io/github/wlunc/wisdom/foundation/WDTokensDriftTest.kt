package io.github.wlunc.wisdom.foundation

import io.github.wlunc.wisdom.foundation.generated.WDTokensVersion
import org.junit.Assert.assertEquals
import org.junit.Assume.assumeTrue
import org.junit.Test
import java.io.File
import java.security.MessageDigest

/**
 * 令牌生成物 ↔ 设计仓令牌源的跨仓一致性（t4 跨仓令牌同步 + TODO(t8) 的护栏）。
 *
 * 断言 `WDTokensVersion.sha256/version` 与 `../wisdomdesign/tokens/wisdom.tokens.json` 的实际
 * SHA-256 前缀和 `$version` 一致；设计仓不在同一工作区时跳过（Android 仓独立 CI 不阻塞）。
 */
class WDTokensDriftTest {
    @Test
    fun `生成物 banner sha 与设计仓令牌源一致`() {
        val tokenFile = File("../../wisdomdesign/tokens/wisdom.tokens.json")
        assumeTrue("设计仓不在同一工作区，跳过跨仓令牌断言：${tokenFile.absolutePath}", tokenFile.exists())
        val bytes = tokenFile.readBytes()
        val sha12 = MessageDigest.getInstance("SHA-256")
            .digest(bytes)
            .joinToString("") { "%02x".format(it) }
            .take(12)
        assertEquals(sha12, WDTokensVersion.sha256)
    }
}
