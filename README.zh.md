# Qsip Box 与 Qsip Plus | 安卓电话交换机和 SIP 网络电话

[فارسی](README.fa.md) · [English](README.md) · [العربية](README.ar.md) · [Français](README.fr.md) · [Deutsch](README.de.md) · **简体中文** · [Русский](README.ru.md)

> **为打破全球垄断而打造**

用一部安卓手机为家庭或小型办公室搭建电话交换机。同一私人 Wi-Fi 下的同事可以拨打分机、发送消息或发起视频通话。试用这些功能无需租用服务器、购买外线或注册云账户。

## 该安装哪个应用？

**Qsip Box** 在主机上运行交换机，主机分机号为 200。访客也用 Box 聊天和视频通话。**Qsip Plus** 支持最多四个 SIP 账户的语音通话，可接入兼容的 Issabel 或 Asterisk 分机。

## 下载安卓安装包

[**Qsip Box 0.4.0**](https://raw.githubusercontent.com/trade110/QsipBox/main/downloads/QsipBox-0.4.0-Plus.apk) · [**Qsip Plus 0.7.0**](https://raw.githubusercontent.com/trade110/QsipBox/main/downloads/Qsip-0.7.0-Plus.apk) · [SHA-256](downloads/SHA256SUMS)

实验版适用于 Android 8 及以上的 ARM64 设备，请更新 Android System WebView。Plus 与 Intl 可以共存，数据各自独立。卸载旧版前请先导出录音。

![Qsip Box 与 Qsip Plus | 安卓电话交换机和 SIP 网络电话](docs/intl.png)

## Qsip Box 的功能

- 主机分机为 200，Wi-Fi 分机为 201 和 202。模拟测试中，使用独立线路和不同目标完成了三路并发通话。目标忙时不提供排队。
- 在同一活动 IPv4 网络上最多注册五条 SIP 线路。可分别指定来电目标和访客外呼权限。在主机拨号盘选择线路，或在国内号码前加上 91 至 95 的线路前缀。外呼可能产生运营商费用。
- 消息仅保留到本次会话结束。双人视频优先尝试 WebRTC，必要时可通过主机以较低分辨率转发。视频通话时请保持应用在前台。可选用 Android Keystore 加密保存设置。

## Qsip Plus 的功能

- 切换账户、保持通话、转接、发送 DTMF、合并两路通话、语音信箱、勿扰模式，以及在兼容服务器上使用 SIP 302 呼叫转移。
- 从手机通讯录选择联系人，在本地保存联系人，从 Android 或 XML 导入可访问的通话记录。事先征得所有参与者同意后，可将单路通话录制为 WAV。支持导出或在 7、30、90 天后自动清理。
- 显示麦克风和扬声器电平，调节增益，支持回声消除、降噪和静音检测。具体效果取决于设备和编解码器。

## 两部手机完成首次通话

1. 将两部手机连到允许设备互访的私人 Wi-Fi。在第一部手机上打开 Box 设置，启用 Wi-Fi 分机，保持运营商外线关闭，启动交换机。
2. 在第二部手机的 Plus 中使用独立测试账户。仅为本次私网测试在安全设置中允许传统 UDP。输入 Box 显示的主机 IPv4 地址、UDP 端口 5098、分机号 201 及其专用 SIP 密码。阅读未加密连接警告。拨打 200，然后从主机回拨 201。
3. 使用聊天和视频时，在第二部手机打开 Box，无需再次启动交换机。粘贴主机聊天页为 201 提供的专属连接码。请对连接码保密。加入聊天和注册 SIP 是两个独立步骤。

![Qsip Box · 两部手机完成首次通话](docs/preview.png)

## 能接入 NGN 线路吗？

运营商必须允许在当前连接上直接注册 SIP。使用 FD 或 TD 路由器时请选择 Wi-Fi。直接使用手机数据时仅支持分机 200。Box 不能合并不同运营商的独立网络。请与运营商共同测试线路。

## 隐私与当前限制

**Box 的 UDP SIP 信令和 RTP 语音均未加密。仅限可信局域网使用，切勿将端口暴露到互联网。** 聊天通过可信主机使用 TLS 转发，不保证端到端加密。Plus 在兼容服务器上默认使用 TLS 和 SRTP，支持管理员签发的设备证书配置。本地通话记录和录音没有单独加密。

本版不支持跨网络漫游、安全扫码注册、交互式语音菜单、呼叫排队、离线消息投递、紧急呼叫或运营商视频。测试使用模拟流量，尚未验证真实手机、运营商线路和 WebRTC 直连。

## 通知和更新

在 Box 的设置或 Plus 的高级设置中打开“通知和更新”。可以手动检查，也可选择启用每日检查。GitHub 会收到 IP 地址等连接信息，检查请求不包含账户资料或消息。需手动安装更新。

点按消息通知可打开聊天，通知不显示消息正文。按主屏幕键可让会话在后台继续。强制停止、重启、省电限制或切换网络都可能中断连接。

## 技术信息与参与贡献

两款应用均使用 PJSIP。Box 可使用 G.711 A-law 和 μ-law、G.722 以及 Opus。Plus 还提供 iLBC、GSM 和 Speex 配置。实际编解码器取决于构建版本和对端支持。反馈问题时请提供机型、Android 版本、网络类型和复现步骤，删除密码、连接码和个人信息。

[GitHub Issues](https://github.com/trade110/QsipBox/issues) · [Qsip Box](pbx.c) · [Qsip Plus](mobile/) · [Android](BUILD.md) · [SIP](tests/interop-results.txt) · [Tests](tests/results.txt) · [Security](SECURITY.md) · [QR](examples/pairing_demo.py)

GPL v2 [COPYING](COPYING) · Vazirmatn [OFL](assets/OFL.txt) · [PJPROJECT 2.17, OpenSSL 3.5.5, Opus 1.5.2](vendor-src/SHA256SUMS)
