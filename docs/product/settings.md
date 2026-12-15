# Settings

Reach the wallets, protect the app, tune currency, language and appearance, choose networks, read about the app, and turn on developer tools.

1. Settings lists Wallets, Security, Notifications, Appearance, Preferences, WalletConnect, About Us and, once turned on, Developer.
2. Appearance: on Android, Quick actions lets you keep wallet shortcuts in the asset menu (the default) or display them below the balance, applying to all wallets on this device and surviving a restart, and Theme switches between System, Light and Dark.
3. Preferences: Currency (a searchable list with "Recommended" above "All"), Language, Networks and Contacts.
4. 安全设置第一组为启用密码和开启后可见的验证间隔。Android 第二组依次为隐藏余额、隐私遮罩、禁止截屏，始终可用。
5. Networks: a Status row with the API, the Stream and each Gem Wallet Node with its latency; per network, the node in use (Gem Wallet Node per region, or one the user added) and the block explorer.
6. Notifications includes a push switch and a link to Price Alerts. The app ignores legacy support notifications.
7. About Us lists Terms of Service, Privacy Policy, Visit Website, the [GitHub repository](https://github.com/ormaie/wallet) and Version.

```mermaid
flowchart LR
    A[Gem opens] --> C[Covered until Face ID, Touch ID or passcode]
    B[Gem returns from the background] --> D{Lock period passed?}
    D -- no --> E[Gem as it was]
    D -- yes --> C
    C -- success --> E
    C -- cancelled --> F[Still covered, asks again] --> C
```

```mermaid
flowchart LR
    A[Add node] --> B[Type, paste or scan URL] --> C[Check: Chain ID, In Sync, Latest Block against the Gem Wallet Node, Latency] --> D[Import] --> E[Node selected]
```

## Expected results

| When | Expected | Why |
|---|---|---|
| A currency has no exchange rate | Currency does not offer it | |
| The user picks a currency | every value in the app converts at once | |
| The user opens Language | the system's per-app language setting opens | |
| Hide Balance is turned on | balances are masked everywhere, with no prompt | |
| Gem opens with the lock on | nothing of the wallet shows until the user unlocks | |
| The unlock prompt is open | Gem stays covered behind it | |
| A push is tapped or a link opens Gem while the lock is on | the target opens, and the wallet switches if it must, only after the user unlocks | nothing moves behind the cover; Android holds the pending route the same way |
| The lock period has passed, whatever the app was doing | the lock re-engages | |
| The user returns before the lock period passes | the app stays unlocked, and the period starts again the next time the user leaves the app | time spent in the app never counts, so a Face ID prompt for a transaction is not followed by an unlock prompt |
| Android 首次读取屏幕隐私设置 | 隐私遮罩继承原应用锁状态一次，禁止截屏默认关闭 | 后续切换密码不改变这两个选择 |
| Android 打开最近任务 | 隐私遮罩或禁止截屏开启时隐藏预览，均关闭时允许显示普通页面 | 即使开启密码也可能显示上次的页面 |
| Android 下拉通知栏或分屏失焦 | 仅开启隐私遮罩时遮挡普通页面，恢复焦点即撤除 | 失焦不会启动锁定计时 |
| Android 开启禁止截屏 | 保护窗口免受系统截屏、录屏及非安全投屏 | 不改变失焦遮罩 |
| Android 创建、验证、导入或查看助记词和私钥 | 强制开启遮罩及截屏保护 | 离开最后一个敏感页面后恢复用户设置 |
| 隐私遮罩开启，应用请求身份验证或通知权限 | 保持页面显示，进入后台时立即遮挡 | 首次申请照片或相机权限时仍遮挡 |
| A WalletConnect request is open when the lock period passes | the lock still re-engages; the request cannot hold it off | |
| A sheet or dialog is open when the lock re-engages | the lock covers it, cancelled prompt or not, and it is still open after unlocking | nothing Gem shows sits above the lock |
| The phone is turned or the appearance changes while the unlock prompt is open | the same prompt stays open and unlocks the app | Android recreates the screen; cancelling the prompt then crashed the app |
| The phone is turned or the appearance changes while Gem is locked with a sheet or dialog open | the lock covers everything, cancelled prompt or not, and the sheet or dialog is open again after unlocking | Android recreates the screen, and its content waits for the unlock |
| The phone is turned, or the appearance, text size or language changes, while Gem is unlocked | Gem stays unlocked, and a transaction prompt open at the time still completes | that is not leaving Gem; Android recreates the screen, and counting it as leaving asked to unlock again with Immediately and kept Confirm loading for 5 minutes |
| The lock is on but the device passcode was turned off | the lock stays and says the device passcode is off and must be turned on to open Gem | the lock relies on the device passcode, so there is nothing else to unlock with |
| The user turns the push switch on | the app asks the system for permission; once the system has asked, the system settings open instead | the system shows its own prompt only once |
| The user turned the push switch on, allows notifications in the system settings and returns to Gem | the switch shows on | the user already chose push; only the permission was missing |
| The user turned the push switch off and allows notifications in the system settings | the switch stays off | the system permission does not override the user's choice |
| Notifications are turned off in the system settings and the user returns to Gem | the switch shows off, and the app offers push again like any device without the permission | the switch shows whether pushes can arrive |
| A wallet is created or imported, including one that was already on the device | the app offers push right after | |
| A network API does not expose a latest block, such as HyperCore | the node row shows a dash for Latest Block and still measures the API response latency | a missing capability is not a failed node |
| A network's selected node is no longer offered, because an update removed it or the added node is gone | from the next launch the network uses the US Gem Wallet Node and Networks shows it selected | a node the app no longer lists may no longer answer |
| The user confirms deleting an added node | the node is removed, and if it was selected the US Gem Wallet Node takes over | |
| The user cancels deleting an added node | the node stays in the list as it was | |
| The user types spaces around a node URL that was already checked | the check result and Import stay | spaces are not part of the URL, so the node is the same |
| The user types a node URL that is not https or whose host is not a dotted name, such as `rpc..example.com` | both apps say Invalid URL under the field and Import stays off | the app rejects the address before asking any node, so the error names the address and not the connection |
| The node does not answer, or answers for another network | both apps show the error in its own row below the field and Import stays off | the address is valid, so the error belongs to the check, as a failed token lookup does |
| The user taps the error row of a refused node | both apps open the Why Can't I Add a Custom Node page of the docs | the row names what failed; the page says how to fix it and warns about the fake balance scam |
| The node's block height is behind the Gem Wallet Node by more than 30 blocks, and never less than 5 minutes of blocks | both apps say "This node is behind the network and may show wrong data" below the field and Import stays off | such a node shows old or made-up balances, as a private copy of a network does in scams that then ask to pay "gas"; the height is compared, not the block time, so a wrong phone clock does not refuse a good node; when the Gem Wallet Node does not answer, a latest block older than the same margin is refused instead |
| The app has offered push | it asks again no sooner than 30 days later, unless the user turned push off, or notifications are not allowed after the system has asked | after a refusal only the system settings can turn notifications on, and opening them unasked would interrupt the user |
| The user taps a push | the app switches to the wallet the push belongs to, then opens the transaction or the asset | |
| A newer release exists | "New update available!" at launch, with Update and Skip, and in About Us | |
| The user taps Update in the Mac app | the DMG of that version downloads, and Update App in About Us downloads the latest DMG | the Mac app is installed from a DMG, not a store |
| The update is required | no Skip | |
| The user closes the update prompt | it counts as Skip | |
| The user skipped a version | that version is not offered again | |
| The user long-presses Version | Developer turns on or off | |

## Platform differences

| When | iOS | Android | Expected |
|---|---|---|---|
| 需要隐藏最近任务预览时 | 使用应用标志遮挡 | 使用应用背景色，Android 13 起独立禁用预览，旧版本在暂停时临时保护窗口 | 旧版系统保存快照的时机可能早于应用暂停 |
| The device passcode is off while the lock is on | the lock screen explains it in text | the lock screen explains it and opens screen lock setup | Intentional: iOS has no public way to open passcode settings |
| The user presses Back on the lock screen | not applicable | Gem goes to the background, as Back does on its first screen | Intentional: iOS has no Back |
| The user opens Developer | includes a deep link URL tool | includes a platform store setting | Intentional (developer-only) |
| The build cannot push (F-Droid) | not applicable | Settings does not list Notifications, so neither the push switch nor Price Alerts is reachable | Intentional: the build has no push service |

## Rules

- Adding a display currency must not break older app versions.
- Nothing is pushed without the user's permission.
- Every push plays the phone's default sound; the user turns it off in the phone's settings.
