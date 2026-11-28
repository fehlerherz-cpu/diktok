package dev.bench.tiktokcleaner

import android.util.Log
import de.robv.android.xposed.IXposedHookLoadPackage
import de.robv.android.xposed.XC_MethodHook
import de.robv.android.xposed.XposedHelpers
import de.robv.android.xposed.callbacks.XC_LoadPackage

class MainHook : IXposedHookLoadPackage {

        companion object {
                    const val TAG = "TikTokCleaner"
                            const val TIKTOK_PKG = "com.zhiliaoapp.musically"
        }

            override fun handleLoadPackage(lpparam: XC_LoadPackage.LoadPackageParam) {
                        if (lpparam.packageName != TIKTOK_PKG) return
                                Log.d(TAG, "TikTokCleaner hooked into TikTok")

                                        hookAds(lpparam.classLoader)
                                                hookWatermark(lpparam.classLoader)
                                                        hookMiniSeries(lpparam.classLoader)
            }

                // ── ADS ──────────────────────────────────────────────────────────────────

                    private fun hookAds(cl: ClassLoader) {
                                safe("isAd hook") {
                                                XposedHelpers.findAndHookMethod(
                                                                    "com.ss.android.ugc.aweme.feed.model.Aweme",
                                                                                    cl,
                                                                                                    "isAd",
                                                                                                                    object : XC_MethodHook() {
                                                                                                                                            override fun afterHookedMethod(param: MethodHookParam) {
                                                                                                                                                                        param.result = false
                                                                                                                                            }
                                                                                                                    }
                                                )
                                }

                                        safe("getAdTag hook") {
                                                        XposedHelpers.findAndHookMethod(
                                                                            "com.ss.android.ugc.aweme.feed.model.Aweme",
                                                                                            cl,
                                                                                                            "getAdTag",
                                                                                                                            object : XC_MethodHook() {
                                                                                                                                                    override fun afterHookedMethod(param: MethodHookParam) {
                                                                                                                                                                                param.result = 0
                                                                                                                                                    }
                                                                                                                            }
                                                        )
                                        }

                                                // Block ad impression tracker — stops ad requests firing
                                                        safe("ad tracker hook") {
                                                                        XposedHelpers.findAndHookMethod(
                                                                                            "com.ss.android.ugc.aweme.ads.AdImpressTracker",
                                                                                                            cl,
                                                                                                                            "trackImpression",
                                                                                                                                            Object::class.java,
                                                                                                                                                            object : XC_MethodHook() {
                                                                                                                                                                                    override fun beforeHookedMethod(param: MethodHookParam) {
                                                                                                                                                                                                                param.result = null // swallow
                                                                                                                                                                                    }
                                                                                                                                                            }
                                                                        )
                                                        }
                    }

                        // ── WATERMARK ─────────────────────────────────────────────────────────────

                            private fun hookWatermark(cl: ClassLoader) {
                                        // Forces watermark-free flag on every video object
                                                safe("watermark hook") {
                                                                XposedHelpers.findAndHookMethod(
                                                                                    "com.ss.android.ugc.aweme.feed.model.Aweme",
                                                                                                    cl,
                                                                                                                    "isWatermarkFree",
                                                                                                                                    object : XC_MethodHook() {
                                                                                                                                                            override fun afterHookedMethod(param: MethodHookParam) {
                                                                                                                                                                                        param.result = true
                                                                                                                                                            }
                                                                                                                                    }
                                                                )
                                                }

                                                        // Forces download permission on every video
                                                                safe("download auth hook") {
                                                                                XposedHelpers.findAndHookMethod(
                                                                                                    "com.ss.android.ugc.aweme.feed.model.Aweme",
                                                                                                                    cl,
                                                                                                                                    "isDownloadable",
                                                                                                                                                    object : XC_MethodHook() {
                                                                                                                                                                            override fun afterHookedMethod(param: MethodHookParam) {
                                                                                                                                                                                                        param.result = true
                                                                                                                                                                            }
                                                                                                                                                    }
                                                                                )
                                                                }
                            }

                                // ── MINI SERIES ───────────────────────────────────────────────────────────

                                    private fun hookMiniSeries(cl: ClassLoader) {
                                                // Mini Series content_type == 61 — returning false hides from feed
                                                        safe("series isSeriesContent hook") {
                                                                        XposedHelpers.findAndHookMethod(
                                                                                            "com.ss.android.ugc.aweme.feed.model.Aweme",
                                                                                                            cl,
                                                                                                                            "isSeriesContent",
                                                                                                                                            object : XC_MethodHook() {
                                                                                                                                                                    override fun afterHookedMethod(param: MethodHookParam) {
                                                                                                                                                                                                param.result = false
                                                                                                                                                                    }
                                                                                                                                            }
                                                                        )
                                                        }

                                                                // Block Series entry point banner in feed
                                                                        safe("series banner hook") {
                                                                                        XposedHelpers.findAndHookMethod(
                                                                                                            "com.ss.android.ugc.aweme.series.SeriesEntryHelper",
                                                                                                                            cl,
                                                                                                                                            "shouldShowSeriesEntry",
                                                                                                                                                            object : XC_MethodHook() {
                                                                                                                                                                                    override fun afterHookedMethod(param: MethodHookParam) {
                                                                                                                                                                                                                param.result = false
                                                                                                                                                                                    }
                                                                                                                                                            }
                                                                                        )
                                                                        }
                                    }

                                        // ── UTIL ──────────────────────────────────────────────────────────────────

                                            private fun safe(tag: String, block: () -> Unit) {
                                                        try {
                                                                        block()
                                                                                    Log.d(TAG, "✓ $tag")
                                                        } catch (e: Throwable) {
                                                                        Log.w(TAG, "✗ $tag — ${e.message}")
                                                                                    // non-fatal: other hooks still run
                                                        }
                                            }
}
                                                                                                                                            }
                                                                                                                    }
                                                )
                                }
        }
}