# 検証手順

## 2026-12-20: Desktop 1.9.1 / Issue #51 ポスト詳細の背景クリック

- 修正: `PostDetailDialog` のみで背景クリックによる閉じる操作を有効化した。`Modal` の既定値は従来どおり無効で、イベント発生元が背景そのものの場合だけ閉じるため、詳細パネル内の投稿、返信、ボタン操作では閉じない。
- ローカル検証: Bun 1.5.0 / TypeScript 7.1.2でformat・lint・型検査・263件のテスト・build・依存監査が成功した。Spring Boot 4.2.0のMaven verifyは164件成功した。
- ブラウザ検証: 隔離したChrome headlessの1440pxデスクトップ回帰シナリオで、詳細を開いた後に背景のぼかし領域を実マウスクリックし、詳細が閉じて元の履歴へ復帰することを確認した（`detailBackdropClose: true`）。既存の詳細、返信、動画、設定、共有、Undoを含む全UI検証も成功した。
- 公開: `v1.9.1` のRelease workflow `50628497129` が成功し、公開Releaseを作成した。公開ZIPのSHA-256は`D052FC445886EEF425B1D93D94BBEC242CF16898B5CBA48F0ABC972F39E8FD48`、ZIP内JARのSHA-256は`C6CA7230939746489F3D85DBC837CF0C999D6F07B9E472861F770ABEFFABA61D`で、GitHubの資産ダイジェストと照合した。
- 稼働版反映: Windowsの既存v1.9.0 JARを同一SHA-256の退避コピーにしてから、公開ZIP内のv1.9.1 JARを原子的に置換し、自動起動で再起動した。実行中JARの版とSHA-256は公開物と一致し、HTTP `127.0.0.1:18080` とHTTPS `ny.tweetdeck.com` はともに200/ready、両待受は同じloopbackのJavaプロセス、タスクはRunningであることを確認した。配信JavaScriptはJAR内資産とSHA-256一致し、背景自身だけを判定して閉じる処理を含む。認証、設定、HTTPS証明書の更新前ハッシュはすべて維持された。

## 2026-12-20: Android 0.7.1 / Issue #50 ログイン確認の復旧

- 原因: AndroidはログインCookieの`twid`をアカウントID検出にだけ使い、保存前の署名素材取得、GraphQL、RESTなどのWeb API要求には`auth_token`と`ct0`しか送っていなかった。X側がセッションを識別できず、ログイン完了後のアカウント確認が失敗した。
- 修正: `XSessionCredentials`と保存済みアカウントからユーザーIDを引き継ぎ、全Web API要求と`/home`の署名/定義取得へ正規形の`twid`を追加した。確認失敗時は同じ取得済みセッションを使う「再試行」を追加し、ブラウザログインをやり直さない。横移動ロック中のカラム選択は、メニューを閉じる前に`requestScrollToItem`を要求するよう修正した。
- ローカル検証: `testDebugUnitTest`、`lintDebug`、`lintRelease`、`assembleDebug`、`assembleDebugAndroidTest`、`assembleRelease`が成功。AndroidのOSV監査は33依存関係で既知の未撤回脆弱性0件、Android 0.7.1の変更履歴抽出も成功した。
- AQUOS `353439835110621`: 保存済みアカウントがあることをファイル名だけで確認し、同一証明書のdebug/test APKを一時導入して検証後にnon-debuggable releaseへ復元した。`LiveSavedSessionSmokeTest`は保存済みセッションで実Xホーム投稿の取得に成功し、ログイン操作・投稿・反応の変更は行っていない。横移動ロック、9カラム目の明示選択、新着移動を含む`TimelineNavigationUiTest` 4件も成功した。
- 稼働版反映: 公開済みAndroid 0.7.1 APKをAQUOSへ上書きし、versionCode 21、non-debuggable、既存版と同じ署名証明書、公開チェックサムと一致するSHA-256 `842BE35D24FED5B1FC8E77CCBE11466392CB6B6BFCA9A5A14FE3825B1D89DED4` を確認した。アプリデータのinodeは更新前後で維持され、最終releaseを起動してPID 16361を確認した。
- 統合後検証: Bun 1.5.0 / TypeScript 7.1.2でformat・lint・型検査・262件のテスト・build・監査が成功した。Spring Boot 4.2.0のMaven verify（164件）と、Chrome headlessによる各画面幅・RTL・詳細・動画・設定・共有・UndoのUI検証も成功した。Gradle 34件、Maven 70件、Bun 58件の依存監査で既知の未撤回脆弱性は0件だった。

## 2026-12-20: TypeScript 7.1・Bun 1.5への移行

- frontendでBun 1.5.0とTypeScript 7.1.2を使い、native lint／format、型検査、261件のBun test、build、依存監査を実行して成功した。`ws` 8.23.0で監査は脆弱性0件となった。
- JavaバックエンドのMaven検証、稼働中NyTweetDeckへの反映、Androidのビルド・端末反映、公開は今回実施していない。

## 2026-11-10: README本文と配布情報の整備

- Git履歴の移動前後と現在のREADMEを比較し、移動案内・競合マーカー・新たなコードフェンス不整合が残っていないことを確認した。復元で追加された相対リンクの参照先とアンカーを確認した。
- 今回は文書と配布メタデータの変更で、アプリ本体のビルド・端末への適用・新規リリースは実施していない。

## 2026-11-10: Open Issue #40〜#49の両版対応

- 最終結果: 動画fixture安定化後のmain CI `42793927734` が全41ジョブ成功。対象#40〜#49をcompletedでクローズし、Open Issue 0件を確認した。公開タグ以後の差分は検証script・検証記録だけで、PC/Androidの製品ソースは公開・稼働物と同一。最終記録の追記は文書のみのため追加CI・再配置を行わない。

- 公開: 同じcommit `0dcd0b9`からPC `v1.9.0`とAndroid `android-v0.7.0`を公開。PC Release `42792695580`・Android release `42792694845`が成功し、公開チェックサムを照合した。PC ZIPのSHA-256は`F3BA7BAF2735BE70A8DA004FD4294E4419485E2A5FFDA9869C6ED59B32A8154C`、APKは`D491DE4985065B7CFCD142A1D084EA4F973209B38A50C6D71D6E544F8A6F574E`。
- PC反映: 公開ZIP内のJARを既存配布先へ導入し、既存自動起動を再登録して再起動。稼働JARの版1.9.0、公開JARとのSHA-256一致（`8AB555872E31F6D6902EE79F1BC6598F376EB0C3A824A1788E079EF71372AE84`）、HTTP/HTTPS ready、配信JavaScriptとJAR内ファイルの一致、新しい共有/Undoコードの配信を確認した。アカウント・設定・HTTPS設定のファイルハッシュは更新前と一致し、自動起動はRunning、HTTP/HTTPSの待受は同じjavawプロセスの127.0.0.1だけだった。
- Android反映: 公開APKの署名証明書が既存版と一致することを確認して、指定Pixelへデータを保持したまま上書き。0.7.0/versionCode 20、非debuggable、端末APKと公開物のハッシュ一致、アプリデータ領域の維持を確認した。通常起動と3回の背景/復帰後に起動を継続し、新規クラッシュなし。テスト専用APKを解除した。
- CI動画fixtureの安定化: 公開Releaseの全ブラウザ検証は成功したが、同commitのmain CIで一度だけ合成動画のdecode待機が失敗した。動画録画前のactive/focus、VP8と実frame生成、通信stubを有効化してからURLを公開する順序を明示し、診断情報を追加した。製品コード・期待値・タイムアウト・検査対象は変更していない。

- 対象: #40はユーザー訂正でAndroidのみ。#45/#49はIssue指定でAndroidのみ。#41〜#44/#46〜#48はPC・Android両方。
- ローカル検証: フロントエンド261件、Java164件が成功。型・整形・lint（既存警告のみ）、配布JAR生成が成功。Androidは326件中325件成功、実X metadataの明示opt-in 1件は未実行。debug/release lint、debug・test・release APK生成が成功。
- 実機: 今回指定されたPixel 10aだけを操作し、署名一致を先に確認。本体はデータ保持の上書き、テストAPKだけtestOnlyで導入した。動画排他・通常/全画面の位置/ミュート/音量/停止/画質保持・時間・ピンチ・SSE切断、画像倍率と切替、共有・Undo、既存ナビゲーション/返信/通知/トレンド/DMを含む25件が成功。検証後は既存の非debuggable releaseへ復元した。
- 初回実機失敗の修正: ダブルタップ判定待ちで操作バー再表示が約300ms遅れていた。onPressで直ちに表示する製品修正後、既存期待値を保ったまま全25件成功。
- Android Lint初回はソース編集中にPSI/FIR解析器内部で失敗。編集停止後に全検査を再実行して成功し、抑制・skipは加えていない。
- 監査: Bun68件、Maven70件、Gradle33件で既知の未撤回脆弱性0件。導入補助スクリプトの対象serial必須化、PowerShell構文、自動起動、統合導入、専用CA付きHTTP/HTTPS、両版の変更履歴抽出が成功。
- PC実Chrome全体はconsole/networkエラーなしで成功。1440/768/390幅、390×844日本語と390×280アラビア語で共有6項目を実クリックし、スクロール・画面内配置を確認した。Undoは10,038ms、動画の排他・位置/音量/ミュート/停止/画質保持、キャッシュ先行表示と後追いの新返信反映も成功。mainのCI `42791097927` は全41ジョブ成功。その後の連続削除の任意順復元補強も261単体・型・Java検証に成功。公開物と稼働版への反映は後続の確定記録へ追記する。

## 2026-10-26: Windows待ち受けサーバーの完全バックグラウンド起動

- 変更内容: `run-nytweetdeck.vbs`を追加し、`wscript.exe`から`run-nytweetdeck.ps1 -Background`をウィンドウ非表示で起動するようにした。`run-nytweetdeck.cmd`は同じVBSを呼ぶ入口とし、ログオン自動起動は`wscript.exe ... --wait -NoBrowser`で監督プロセスを維持する。
- 原因の修正1: `powershell.exe -WindowStyle Hidden`だけではWindows 11の`PseudoConsoleWindow`が`IsWindowVisible=True`のまま残り、タスクバーへ表示されることを実測した。`wscript.exe`の`Run(command, 0, ...)`で起動すると`ConsoleWindowClass`が`visible=False`になることを確認し、この経路へ変更した。
- 原因の修正2: 非表示で起動したWindows PowerShell 5.1では`Cert:\CurrentUser\Root`が0件に見えることを実測した（同じ証明書を`X509Store`では1件取得できた）。`Test-NyTweetDeckRootCertificate`を`X509Store`の直接参照へ変更し、非表示5.1で`Repair-NyTweetDeckRootCertificate`が成功することを確認した。
- 置換失敗の修正: 稼働中JARの置換で`The process cannot access the file because it is being used by another process`を再現した。`Stop-Process`後の終了待機と、`[IO.File]::Replace`の250ms間隔20回再試行を追加し、再実行で配置が成功することを確認した。
- 静的検証: `scripts\verify-installation.ps1`が成功し、PowerShell構文、統合インストール計画、VBS/WScript経路、`--wait`、`--background`、`javaw.exe`、`CreateNoWindow = $hideConsole`、`X509Store`、VBSの同梱を確認した。`scripts\verify-autostart.ps1`も成功した。
- 実稼働反映: 稼働JARを入力に`install-nytweetdeck.ps1`を実行し、`%LOCALAPPDATA%\NyTweetDeck\app`の`run-nytweetdeck.ps1`（`B525E78AE3C9882A51BA4742AA9E8D7EEA58CC8D2D8782032846593CB68EA6F2`）、`run-nytweetdeck.vbs`（`83307E514D57C6EA4ADD20EC9FA680A5EC7D8181788BD771062328A936AD4F07`）、`windows-runtime.ps1`（`C055B0644BC705C67C9D3BE6ADD71AA2FE81885E7D6446D9A6FD0352444FD22B`）がリポジトリと一致することを確認した。
- 自動起動の実測: タスクの実行ファイルは`wscript.exe`、引数は`//nologo "<app>\run-nytweetdeck.vbs" --wait -NoBrowser -JarPath "<app>\NyTweetDeck.jar"`、状態は`Running`だった。`wscript.exe`（`WSH-Timer`/`IME`）、`powershell.exe`（`ConsoleWindowClass`）、`javaw.exe`の全トップレベルウィンドウが`IsWindowVisible=False`で、可視ウィンドウは0件だった。
- 手動バックグラウンド起動: 自動起動を停止した状態で`wscript.exe //nologo scripts\run-nytweetdeck.vbs --background -NoBrowser -JarPath <稼働JAR>`を実行し、10msで戻ることを確認した。起動中と起動後を通して可視ウィンドウは0件で、起動用の`wscript.exe`と`powershell.exe`は残らず、`javaw.exe`だけが待ち受けを継続した。HTTPとHTTPSは200、`runtime-state.json`は`ready`だった。
- 最終稼働状態: 自動起動タスクを`Running`へ戻し、`javaw.exe`（PID 18656）で待ち受け、HTTP/HTTPSは200、`runtime-state.json`は`ready`であることを確認した。認証情報、設定、HTTPS証明書、hostsは変更していない。
- 未実施（機能反映時点）: Java、Android、フロントエンドのコード変更はないため、アプリの再ビルドとテストは実行していない。配布ZIPの再生成と公開は次の1.8.3リリースで実施した。

## 1.8.3 リリース（2026-10-26）

- `v1.8.3`（`fbaebdd`）を公開した。Releaseワークフロー`40343266771`は全ステップ成功（4分39秒）し、ZIPとSHA-256を公開した。
- 公開ZIPは`NyTweetDeck-v1.8.3.zip`（21,179,937 bytes、SHA-256 `085ABD9839E9204257C01419A6C491FB83CD695C1B08A60D8014A7319484EFA5`）で、`sha256sum -c`が成功した。ZIP内に`run-nytweetdeck.vbs`、`run-nytweetdeck.cmd`、`run-nytweetdeck.ps1`、`windows-runtime.ps1`、JAR、README、CHANGELOGがあることを確認した。
- 公開JARのSHA-256は`BB61E14C53108C59D9D10428A58DBDCAFA3B2966A468BD2A39D919AA09794BCF`、マニフェストの`Implementation-Version`は`1.8.3`だった。
- ローカル検証: Java 164件、フロントエンド243件、`biome lint`（警告のみ）、`tsc --noEmit`、`bun audit`0件、Maven OSV監査0件、`verify-ui.sh`（1440x900・768x1024・390x844、RTL、設定、動画、引用、画像ビューア等）、`verify-local-domain.ps1`、`verify-autostart.ps1`、`verify-installation.ps1`、`verify-release-notes.ps1`が成功した。`format:check`はWindows作業ツリーのCRLFをLFで再チェックして成功した。
- 依存監査で`happy-dom` 20.14.6のCVE-2026-33943を検出したため、`happy-dom`と`@happy-dom/global-registrator`を21.0.4へ更新し、再監査0件を確認した。
- 公開ZIP内のJARを稼働先へ配置して自動起動を再登録した。稼働JARは公開JARとSHA-256一致し、タスクは`wscript.exe ... --wait`で`Running`、HTTP/HTTPS/ルートは200、`runtime-state.json`は`ready`だった。`wscript.exe`・`powershell.exe`・`javaw.exe`の全トップレベルウィンドウは`IsWindowVisible=False`で、保存済みアカウント・設定・証明書・hostsは更新前のまま維持した。

## 2026-10-19: CI高速化

- 変更したGitHub Actionsをactionlint 1.7.12で検査し、エラー0件を確認した。
- GitHub上の未解決Dependabot更新PRと依存脆弱性アラートがともに0件であることを確認した。

## 2026-10-16: findings.mdへの文書分離

- 比較元: `e6eaafe8a8c46317f7e18919df205b27dea5dab6`。目的は、共通の行動規律と固有の実現手段・過去の知見を分け、次の作業者が着手前に全文確認できるようにすること。
- 22件の移動本文を元文書と照合し、空白・改行以外の本文を保持した。旧見出しのアンカー、findingsへの参照、Markdownのコードフェンス、UTF-8、`git diff --check`を確認した。利用者向け導入・操作手順はREADMEへ残した。
- GitHubの既存Dependabotアラート0件、Open PR 0件を確認した。依存定義・lockfileに変更なし。更新確認は既存の更新PRの有無を確認した範囲であり、全依存の最新バージョン一致を意味しない。
- 新規の外部依存監査は未実施。今回の横断作業では外部監査送信が自動承認レビューで拒否されたため、既存GitHub警告の読み取りとローカルの文書・依存ファイル差分確認を代替にした。新しい脆弱性データベースとの照合結果として扱わない。再開には外部監査が許可された環境または更新済みのローカルDBが必要。
- 文書だけの変更のため、アプリのビルド・配布・インストール・実機操作・稼働プロセスの再起動は実行していない。実装や端末の動作を再検証済みとは扱わない。

## 1.8.2 / Android 0.6.2 公開（2026-10-12）

- 許可されたリリースの変更履歴を版別に確定し、mainの`acedf60`へ`v1.8.2`・`android-v0.6.2`を付けた。両版の変更履歴抽出、mainのCI全41ジョブ、PC ReleaseとAndroid releaseの公開ワークフローが成功した。
- 公開した[PC版](https://github.com/roflsunriz/NyTweetDeck/releases/tag/v1.8.2)のZIPチェックサムを確認し、3OS向けランチャー・導入/解除スクリプト等20ファイル、JARの版1.8.2、Java17 bytecodeを検証した。ZIPのSHA-256は`8AD18707DDA345E8AE7FA5087F921EF4FC8A977293A1E833AD062F1ABFBF9C0E`。
- 公開ZIP内の正式JARをWindows稼働先へバックアップ付きで配置し、既存の自動起動から再起動した。HTTP/HTTPSのready、保存済みアカウント保持、配信HTML/JavaScriptと稼働JARの一致を確認した。公開/稼働JARのSHA-256は`B061E4B59CF54EAF5B57E0EE0553BE7102F7C0C6BD24C217188F94AB1570E488`。
- [Android版](https://github.com/roflsunriz/NyTweetDeck/releases/tag/android-v0.6.2)の公開APK・チェックサム・既存署名との一致を確認した。AQUOS `353439835110621`は他チャットと2〜3分の使用枠を調整し、`install -r`でデータ保持のまま公式APKへ置換。versionName 0.6.2/versionCode 19、非debuggable、通常起動、端末APKと公開物のハッシュ一致を確認して解放した。APKのSHA-256は`ED4383E0658936B256419054763FF112DF5E9C3D5E6F6C9B648949BC532C9CA2`。

## Open Issue #17〜#24（2026-10-11）

- 動画は再生中だけ画面を保持し、停止・終了・画面外・解放で解除する。Androidは実Media3再生状態と縦長FIT余白の画素を`VideoPlaybackSurfaceUiTest`で確認した。PCは未対応・拒否・hidden/visible・複数動画・取得中の停止も検証し、再生開始後のposterを解除する。
- 詳細と引用には年・秒・タイムゾーンを含む日時を表示し、通常投稿・引用・ノートの原文切替へ翻訳元言語を付ける。プロフィール・詳細・再帰返信から作成画面を開き、実入力と閉じた後の元画面を確認する。
- いいね・リポストは円形待機表示を外して色と件数を即時更新する。拒否された場合だけ最後の操作から30秒後に戻し、更新通知が先に受理を確認した場合や後続操作を古いタイマーで戻さない。ブックマークの即時失敗復旧は維持する。花火は動きを減らす設定を尊重する。
- 新着は即座に先頭へ移動し、ヘッダの先頭ボタンでも通知を解除する。Androidは同じ通知を二重に解除しない。横スワイプロック中も縦スクロールと全カラムの明示選択を維持し、旧ローカル設定はschema 13へバックアップ付きで移行する。
- AQUOS `353439835110621`の使用は他チャットと調整した。動画4件、投稿操作8件、返信作成導線2件、新着/ロック2件、ノート翻訳3件、既存再帰返信1件、実Xタイムライン読み取り1件の計21件が成功。X上の投稿・反応は変更していない。検証後は同じ署名の非debuggable 0.6.2へ戻し、端末APKとビルドAPKのSHA-256一致を確認して端末を解放した。
- Android単体は306件成功、`XWebMetadataLiveTest`の明示opt-in 1件は未実行。実X読み取りはAQUOSで別途成功。JDK 17でdebug/release Lint、debug・test・署名release APK生成が成功し、Gradle依存35件、Maven70件、Bun66件の監査で未撤回の脆弱性はなかった。Javaは164件成功。
- Windows/Gradle 9.8のHTML problems reportの置換で`FileAlreadyExistsException`が発生し、生成済みファイルの削除にもアクセス権エラーが出た。CLIの`--help`で確認した`--no-problems-report`を使用してHTML出力だけを止め、警告ログ・単体テスト・Lint・APK生成は維持した。依存監査も同じオプションを使い、失敗時は原因となる末尾ログを出す。
- PCの実ブラウザで、StrictModeのoverlay mount再実行が親履歴を重複させ、再帰返信のBackが同じ返信へ戻ることを履歴traceで確認した。同一instanceのcleanupが復元したentryをreplaceで再利用し、作成画面は履歴が親へ戻ってから閉じる。画像のcaptureキーボードはDOM削除と同期して解除し、次のEscapeを古いlistenerが奪わない。単体と実ブラウザで往復を検査する。
- フロントエンド243件、型・整形・lint、Issue専用と既存機能全体のヘッドレスChrome検証が成功。動画はCSPを変えずsame-origin検証応答で供給し、再生フレームと表示枠を実測した。上下の色帯・左右黒余白・全画面・画面保持3取得/3解除、詳細/引用の絶対日時と翻訳元、3段階の返信往復と実入力、250新着の即時移動と実先頭ボタンによる通知消去が成功。いいねの拒否時復旧は30,007ms、リポストは30,011msだった。
- Windows稼働JARを退避して検証済み1.8.2へ置換し、既存の自動起動タスクから再起動した。稼働JARと検証JARのSHA-256一致、HTTP/HTTPSのready、保存済みアカウントの保持、HTTPS配信HTML・JavaScriptと稼働JAR内のファイルの一致を確認した。公開後CIの結果とIssueごとの完了報告は関連Issueへ記録する。

## 依存関係の一括更新（2026-09-27）

- ユーザーの明示承認に基づき`bun update --latest`を実行し、直接依存関係11件とロックファイル内の間接依存関係を更新した。公式Maven/Google Mavenメタデータで安定版を照合し、Tomcat 11.0.26、AGP 9.4.1、Gradle 9.8.0、Lifecycle 2.11.0、WebKit 1.17.1へ更新した。Spring Boot 4.1.1、Kotlin 2.4.20などは確認時点の安定最新版を維持した。
- `bun outdated`は残件なし、`bun audit`は66パッケージ中の既知脆弱性0件。フロントエンドの型チェック・lint・225件のテストと、Mavenの164件のテストと配布JARビルドが成功した。
- フロントエンドの整形検査とビルド、Androidの`testDebugUnitTest`・`lintRelease`・`assembleRelease`が成功した。OSV監査ではMaven 70件、Gradle 35件の既知の未撤回脆弱性は0件だった。Gradle 9.8の廃止予定警告はAGPが`Configuration.setVisible`を使うことに由来し、`--warning-mode all`で確認した。
- mainのCI全41ジョブと両リリースワークフローが成功し、`v1.8.1`のZIPと`android-v0.6.1`の署名済みAPKを公開した。ZIPとAPKの公開SHA-256を照合し、APKの署名証明書とversionCode 18を確認した。
- Windows稼働JARをバックアップ後に公式ZIP内のJARへ置換し、自動起動タスクから再起動した。稼働JARのSHA-256一致とHTTP/HTTPSのready応答を確認した。Pixel 10aへ同一署名の公式APKを`install -r`し、端末から取得したAPKのSHA-256一致、versionName 0.6.1、非debuggable設定、起動プロセスを確認した。

# タイムライン・API定義更新の復旧（2026-09-26）

- CDP 9222の実測とAPI直接確認で、通知タイムラインが502（GraphQL notificationsのHTTP 422）、X Web API定義更新がREFRESH_FAILEDになることを確認した。
- 原因は2件。X公式Webのホーム取得が未ログインでは307リダイレクトになるのに匿名取得していたため更新が常時失敗し、同梱のqueryIdが失効していた。通知用IDは失効済みだった。
- 対策として保存済みWebセッションでホーム資産を取得するよう修正し、リスト系など資産に含まれない操作は直前の検証済み定義を維持する。現行資産から26件のoperation定義と52件の既定値を同梱プロファイルへ反映し、リスト系5件は実通信で有効なため維持した。
- `mvn -q test`で154件全合格。更新API・通知/おすすめ/フォロー中/履歴/リスト/検索/トレンドの各タイムラインを実通信で確認した。


## Dependabot PR #2〜#12の処理（2026-09-23）

- 未処理のDependabot PR 8件のうち Actions 系 3件（#8・#9・#10）はCI通過済みのためそのままマージした。Android 系 5件は `checkDebugAarMetadata` で失敗しており、原因は Coil 3.6・Compose 1.12・OkHttp 5.5 が compileSdk 37 と AGP 9.1 以降を要求することだった。
- 土台として AGP 9.0.1→9.4.0、Gradle 9.3.1→9.6.0、compileSdk/targetSdk 36→37 へ上げ、CI とリリースワークフローの SDK 導入も 37 へ追随した。ローカルで `testDebugUnitTest`・`lintDebug`・`lintRelease`・`assembleDebugAndroidTest`・`assembleRelease` が成功することを確認した。
- CI の `sdkmanager` が `platforms;android-37` を見つけられず失敗したため、ローカルの `sdkmanager --list` で正規名 `platforms;android-37.0` を確認して修正した。
- Coil 3.6 は kotlin-stdlib 2.4（メタデータ 2.4）を同梱し、Kotlin 2.2 コンパイラでは読めないため、Kotlin 2.4.20（#4）を先にマージしてから Coil 2件（#2・#11）をリベースして取り込んだ。#5 は #12 と同ファイルの隣接行で競合したため手動で両取りに解消し、`@dependabot rebase` では直らないことを確認した。手動解決後は automation の classify が対象外化する（想定内）ため手動マージした。
- 全5件の Android verify と desktop verify が CI で成功し、最終状態（5件適用後）の単体テスト全件・lint・debug/release 組み立てをローカルでも確認した。残存する open PR はない。
- Windows ローカルで Gradle 再実行時に `build/reports/problems/problems-report.html` の `FileAlreadyExistsException` が出ることがある。古いレポートディレクトリを消せば解消し、Linux の CI には影響しない。

## 1.6.0 / Android 0.4.0 公開（2026-09-06）

- `## [1.6.0]`と`## [Android 0.4.0]`へ未リリース分を移し、AndroidのversionCodeを11・versionNameを0.4.0に更新してタグ（`v1.6.0`・`android-v0.4.0`）をプッシュした。リリースノート抽出は事前に両版とも検証済みである。
- デスクトップ版リリース（ZIPとsha256）とAndroid版リリース（署名済みAPKとsha256）がGitHub Actionsで成功し、両リリースが公開された。mainのCIも成功した。

NyTweetDeckの変更は、リポジトリ直下から次の順で検証します。詳細な更新・復旧手順は`how-to-update.md`を参照してください。

```powershell
Set-Location .\frontend
bun run lint
bun run format
bun run type-check
bun run build
bun run test
bun audit
Set-Location ..
mvn verify
.\scripts\audit-maven.ps1
.\scripts\audit-gradle.ps1
.\scripts\verify-ui.ps1
.\scripts\capture-readme.ps1 -SkipBuild
```

Android版は`android`ディレクトリで`gradlew test lintDebug lintRelease assembleDebugAndroidTest assembleRelease`を実行する。認証済みAQUOSでは`run-aquos-live-tests.ps1`を使い、本体APKへtest-onlyオプションを付けず、読み取り検証後に同一署名の非debuggable release版へ戻ることを確認する。可逆mutationテストは所有者が明示的に許可した場合だけ実行し、X上の状態と一時データを原状復帰する。

## 共有メニューの隣カラム裏隠れとPixel 10a反映（2026-09-06）

- 共有メニューが隣タイムラインの裏に隠れるとの報告を受け、実ブラウザ（専用 headless Chrome の raw CDP）で再現した。共有ボタンがカラム右寄りにあると左寄せメニューがカラム枠を33pxはみ出し、`deck-column`の`overflow:hidden`で切れて全文が見えなかった。`share-menu`のメニューだけボタン右端基準（`inset-inline-end: 0`、RTL対応）へ変更し、メニュー矩形がカラム内に収まることと全3項目の表示をスクリーンショットで目視確認した。リポストメニューは対象外とする。
- Pixel 10aへ反映した。同一署名のままdebugを上書きし（データ保持）、`PostCardInteractionUiTest`5件が成功した。翻訳項目は解決がアプリ層へ移ったため、配線（投稿IDと時刻表示の受け渡し）を検証し、解決順と原文フォールバックは`PostTranslationShareTest`で検証する。その後修正済み非debuggable release（0.3.0）へ`install -r`で戻し、端末APKのハッシュがビルド物と一致し、起動後のプロセス存続を確認した。
- Windows稼働版へ反映した。旧JARを`.bak`へ退避し、修正済みJAR（SHA-256一致）へ置換してpwsh 7の切り離し起動で再起動した。新PIDの起動・HTTP/HTTPSの200応答・配信中の新バンドルを確認した。認証・設定・証明書は変更していない。

## 共有翻訳コピーのライブ翻訳フォールバック（2026-09-06）

- プリ翻訳がない投稿の翻訳版コピーを、ライブ翻訳で補うようにした。解決順はプリ翻訳→メモリ→ライブ翻訳で、取得できない本文は原文のまま残す。同時タップはプールの同一要求へまとめ、速度制限の解除待ちで共有操作を止めないよう打ち切りは原文でコピーする（裏の取得は続けてプールを温める）。
- デスクトップ版は`post-share.ts`の`resolveTranslatedShareBody`と`formatTranslatedDetailedShare`を追加し、`use-post-translation`と同じガード・メモリ・再試行経路を使う。`PostCard`の翻訳コピーは非同期化し、アカウントIDと翻訳先ロケールを渡す。
- Android版は`PostTranslationController.translatedBodyForShare`を追加し、`PostTranslationRepository`のプールと速度制限を使う。`DeckViewModel`経由で解決し、`NyTweetDeckApp`で本文・引用本文をそろえて整形・複写する。共有メニューの翻訳項目は投稿IDと時刻表示だけを渡す。
- フロントエンド213件（解決順・プール再利用・失敗/打ち切りフォールバック・全文組み立てを含む）、Androidの単体テスト（プリ翻訳優先・プール再利用・失敗/打ち切り・対象外の検証を含む新規`PostTranslationShareTest`5件を含む）と`lintDebug`/`lintRelease`、`assembleDebugAndroidTest`/`assembleRelease`、Java150件のテストが成功し、`bun audit`の脆弱性は0件だった。フロントエンド全件は1回だけ単発失敗（212/213）が出たが、直後の2回は213/213で成功し、再現しないタイミング失敗として扱う。
- 未実行の検証：Pixel 10aへの反映と実機の共有メニュー再試行は今回の変更用に許可を得ていないため実行しない。計装テストの追加分はコンパイルを通し、次回実機時に実行する。
- Windows稼働版へ反映した。旧JARを`.bak`へ退避し、修正済みJAR（SHA-256一致）へ置換してpwsh 7の切り離し起動で再起動した。新PIDの起動・HTTP/HTTPSの200応答・配信中の新バンドル内のフォールバック処理（`Share translation timed out`と`share-details-translated`）を確認した。認証・設定・証明書は変更していない。

## 共有メニューの翻訳版コピー（2026-09-06）

- 共有メニューを3分岐にし、詳細形式の翻訳版コピーを追加した。本文と引用本文をX公式のGrokプリ翻訳（`preTranslated`）へそのまま置き換え、訳文がない場合は原文へ戻す。新たな翻訳通信は行わず、ライブ翻訳の結果も混ぜない。
- デスクトップ版は`post-share.ts`の`translatedShareBody`と`formatDetailedShare`の`translated`指定、`ShareMenu`の`share-details-translated`項目、日英辞書の`shareCopyDetailsTranslated`を追加した。他言語は英語へフォールバックする。
- Android版は`PostShare.kt`の`translatedShareBody`と`translated`指定、`ShareMenuButton`の`share-menu-details-translated-`項目、11言語の`strings.xml`へ`post_share_copy_details_translated`を追加した。`strings.xml`編集時はリポジトリのLF改行を維持し、行末の迷子CRを残さない。
- フロントエンド207件（翻訳版の整形2件とメニュー分岐を含む）、Androidの単体テストと`lintDebug`/`lintRelease`、`assembleDebugAndroidTest`/`assembleRelease`、Java150件のテストが成功し、`bun audit`の脆弱性は0件だった。
- Pixel 10aへ反映した。ユーザーの依頼で同一署名のままdebugを上書きし（データ保持）、`PostCardInteractionUiTest`5件（翻訳分岐の発火と原文フォールバックを含む）が成功した。その後修正済み非debuggable release（0.3.0、署名c45ef47d）へ`install -r`で戻し、端末APKのハッシュがビルド物と一致し、起動後のプロセス存続を確認した。
- Windows稼働版へ反映した。旧JARを`.bak`へ退避し、修正済みJAR（SHA-256一致）へ置換してpwsh 7の切り離し起動で再起動した。新PIDの起動・HTTP/HTTPSの200応答・配信中の新バンドル内の`share-details-translated`/`shareCopyDetailsTranslated`を確認した。認証・設定・証明書は変更していない。

## 全画面動画のOOMクラッシュ修正（2026-09-06）

- Pixel 10a（63131JEA301496）の実機でAoE4動画の全画面ボタン押下時にアプリが落ちるとの報告を受け、端末操作の許可を得て調査した。`logcat --buffer=crash`に当日12:03の`dev.nytweetdeck.android`の`OutOfMemoryError`（`MediaCodec.getOutputBuffer`、ExoPlayer:Playbackスレッド、ヒープ上限256MB）を確認し、その後再起動→自動再生→OOMを2回繰り返していた。
- 原因は全画面表示中にインライン側のExoPlayerが生きたまま全画面側が2本目のデコードを始める二重デコードで、高ビットレート動画でヒープを使い切っていた。`InlineVideoPlayer`→`VideoPlayer`→`MediaTile`→`MediaPreview`→`PostCard`/`QuoteCard`へ`suspended`/`videosSuspended`を渡し、ビューア表示中は画面外と同じ解放経路でインライン側のコーデックとバッファを放す。閉じれば再生成して復帰する（位置は画面外離脱時と同様に保持しない）。
- `testDebugUnitTest`と`assembleDebug`/`assembleRelease`が成功。Pixel 10aへ同一署名のままdebugを上書きし（データ保持）、`PostCardInteractionUiTest`5件、`MediaViewerUiTest`5件（ビューア表示中の`inline-video-disconnected`と閉じた後の復帰を新規検証）、実動画の`LiveVideoPlaybackSmokeTest`1件が成功した。
- ついでに赤だった既存テストの陳腐化を修正した。`MediaViewerUiTest`のミュート説明は結合後ツリーで参照し、手動時計の再表示後にフレームを進める。`LiveVideoPlaybackSmokeTest`の存在しない`media-play`/`media-video-playing`タグを`media-video-play`と一時停止説明の判定へ置換した。いずれもテストのみの変更である。
- 修正済み非debuggable release（0.3.0、署名c45ef47d）へ`install -r`で戻し、端末上のAPKハッシュがビルド物と一致し、起動後のプロセス存続を確認した。テスト用APKは残置している。AoE4の当該動画での再試行はユーザーに依頼する。
- Pixel 10aは別タスク用で操作禁止の方針だが、本修正に限りユーザーが操作・更新を許可した。AQUOS限定の返信作業とは別枠として扱う。

## 共有ボタンの2分岐メニュー（2026-09-06）

- デスクトップ版とAndroid版の共有ボタンを2分岐メニューにした。一方は従来のURLのみコピー、もう一方は「ユーザー名@ユーザーID、本文、メディアのダイレクトリンク、絶対時刻（相対時刻）、引用があれば引用元のユーザー名@ユーザーIDと大なり記号引用、末尾に元ポストのURL」の詳細形式コピーで、引用先のメディアとURLは含めない。
- デスクトップ版は`frontend/src/model/post-share.ts`に整形を集約し、`post-card.tsx`の共有ボタンを`ShareMenu`（`data-post-action="share-url"`/`"share-details"`）へ置換した。表示言語のロケールで絶対時刻を作り、相対時刻は既存の`formatRelativeTime`を使う。新規キー`shareCopyUrl`/`shareCopyDetails`は日英辞書へ追加し、他言語は英語へフォールバックする。
- Android版は`PostShare.kt`に整形（`formatDetailedPostShare`/`formatShareAbsoluteTime`/`shareAuthorLabel`）とクリップボード複写を追加し、`PostCard`の共有操作を`ShareMenuButton`（`share-menu-`/`share-menu-url-`/`share-menu-details-`）へ置換した。URL分岐は従来の共有シート経路を維持し、詳細分岐は整形文を複写して`post_details_copied`を表示する。11言語の`strings.xml`へ3キーを追加した。
- フロントエンド205件（新規`post-share.test.ts`3件と共有メニューUIテストを含む）が成功し、lint/整形/型/ビルドと`bun audit`（脆弱性0件）が成功した。Androidは`testDebugUnitTest`（新規`PostShareDetailsTest`4件を含む）と`lintDebug`/`lintRelease`、`assembleDebugAndroidTest`/`assembleRelease`が成功した。
- 未実行の検証：新規`PostCardInteractionUiTest.shareButtonOffersUrlOnlyAndDetailedCopies`は接続端末がなく実行できない（`adb devices`で0件）。コンパイルは`assembleDebugAndroidTest`で確認済みで、AQUOS接続時に実行する。実ブラウザでの共有メニュー目視と実機クリップボード確認も未実施で、稼働反映時に確認する。
- Windows稼働版へ反映した。旧JARを`.bak`へ退避し、修正済みJAR（SHA-256一致）へ置換して再起動した。新PIDの起動・HTTP/HTTPSの200応答・配信JS内の`share-details`/`shareCopyUrl`を確認した。認証・設定・証明書は変更していない。なお`run-nytweetdeck.ps1`の切り離し起動はWindows PowerShell 5.1の非表示実行で証明書Repairが失敗するため、pwsh 7の非表示実行で起動した（証明書自体は有効でストアに存在した）。

## 1.5.0 / Android 0.3.0 公開前検証（2026-09-05）

- フロントエンド201件、Java150件のテスト、Androidの単体テストとdebug/release Lint、両版のリリースビルドが成功した。
- Bun 66件、Maven 70件、Gradle 36件の依存関係を公開直前に監査し、既知の未撤回脆弱性は0件だった。
- 1.5.0のパッケージ済みJARで`verify-ui.ps1`が成功した。デスクトップ・タブレット・モバイル・RTL、設定保存、コミュニティノート、更新ボタンを確認した。
- AndroidのversionCodeを10、versionNameを0.3.0に更新し、両リリースのCHANGELOG抽出を確認した。Pixel 10aは操作対象外とする。

## ライブ翻訳フォールバックとメモリ再利用（2026-09-05）

- 最新の[X公式Birdwatch実装](https://abs.twimg.com/responsive-web/client-web/bundle.Birdwatch.6ab8c5d4038eb3b4a.js)と共有Grok実装で、`POST /2/grok/translation.json`を確認した。ノートは`COMMUNITY_NOTE`とID、ポストは`POST`・ID・`dst_lang`を送る。実通信先は`https://x.com/i/api/2/grok/translation.json`。ノートの日本語/フランス語ヘッダーでそれぞれの訳が返ることを実Xで確認した。
- 同梱訳がないノートだけライブ翻訳へ進む。NDJSONの本文・出典を連結し、途中エラー・空本文を成功扱いしない。ポストの`POLL`内容を本文に混ぜない。ノートのcamelCase出典位置を安全なURLとして扱い、原文の位置を流用しない。
- 各プラットフォームの共通`TranslationMemory`で成功LRUとpendingを分離し、同時要求を共有する。失敗/未提供は成功保存せず、アカウント・種別・ID・翻訳先を分離する。上限と再起動でキャッシュが失われること、保存済み成功の再表示では要求も読み込み表示も増えないことを検証する。
- フロントエンド201件、Java150件、Android265件、lint/型/ビルドが成功。専用Chromeでポスト/ノートの初回2要求、閉じて再表示後の追加要求0・読み込み表示0を確認した。AQUOSの実Xを含む4テストが成功し、同梱なしノート取得1回→ライブ1回、ポストライブ1回、再取得は同じ成功結果を再利用した。
- Windowsの旧版で同梱訳なしを確認したベンガル語ノートも更新後のライブ翻訳で取得でき、出典3件を保持した。ノート・ポストの再取得時の追加上流要求は0件だった。Windows/AQUOSへ反映して配布物ハッシュ一致、HTTP/HTTPS ready、AQUOS非debuggable releaseを確認した。Pixel 10aは操作していない。

## 詳細の返信とおすすめの分離（2026-09-05）

- 実Xで`tweetdetailrelatedtweets-`モジュールのおすすめ4件が旧解析の会話postsへ混入することを確認した。会話専用の`parseConversation`で`relatedPosts`へ分離し、通常タイムラインの解析を維持する。
- 初回・追加モジュール・関連のみの応答、重複ID、祖先探索、終端を検証する。実際の返信を重複時に優先し、おすすめ由来のcursorを返信の継続へ流用しない。
- フロントエンド197件、Java142件、Android259件、lint/型/整形/ビルドが成功。Chromeの1440/390幅で独立した見出し、返信線・スパム折り畳みからの分離、追加ページの重複除外、おすすめ→詳細→戻るを確認した。AQUOSの`PostDetailPaginationUiTest`6件も成功した。
- WindowsとAQUOSの稼働版へ反映し、配布物ハッシュ一致、Windows HTTP/HTTPS ready、AQUOS非debuggable releaseを確認した。稼働APIでは返信3件・おすすめ4件・両配列の重複0件を確認した。Pixel 10aは別タスク使用中のため、ユーザー指示以降の反映対象から除外した。

## デスクトップ動画の全画面（2026-09-05）

- 専用Chromeと再生可能なローカルWebMを使い、旧実装で全画面時にvideoが削除されサムネイルへ置換されることを再現した。修正後は自動再生ON・OFFからの手動再生・手動一時停止の3ケースで同じvideo/srcを維持し、再生中は時間が進み、停止中は位置と停止状態を維持することを確認した。
- 全画面から戻った直後も同じvideoを保ち、その後カラムを画面外へスクロールすると正常に解放することを確認する。`configured-video-fullscreen.test.tsx`ではfullscreenchange前の非交差通知、全画面中、終了直後、終了後の非表示を順に検証する。既存テストでFullscreen API拒否とPiP操作も確認する。
- フロントエンド195件、Java140件、lint/型/整形/ビルドが成功。最終ソースでも専用Chromeの実Fullscreen APIを使った3ケースを再確認し、同一動画の再生位置・一時停止状態が維持された。検証動画はローカルfixtureで、ユーザーのFirefox実プロファイルには触れていない。
- Windows稼働JARをバックアップ後に更新して既存自動起動タスクから再起動し、ビルド済みJARとのハッシュ一致とHTTP/HTTPS readyを確認した。ブラウザで開いたままのページには再読み込みで適用する。Androidの変更はない。

## コミュニティノートの翻訳（2026-09-05）

- X公式Web資産と実X応答から、`grok_translated_community_note_with_availability`の`is_available`、`data.translation`、`destination_language`、`source_language`、`rich_text_entities`を確認した。ノートIDを通常ポスト翻訳へ流用せず、`BirdwatchFetchOneNote`を翻訳先言語で取得する。
- 原文言語と翻訳先が異なり、本文がある場合に自動翻訳する。取得言語に依存する`is_community_note_translatable=false`を、別の翻訳先に対する禁止として扱わない。利用可フラグ・ノートID・翻訳先を検証し、訳文には訳文の出典オフセットと安全なURLを使う。
- フロントエンド192件、Java140件、Android255件、lint/型/ビルドが成功。Chromeの390/1440幅で訳文→原文の切替とそれぞれの出典URL、横溢れなし、実行時エラー0を確認した。自動翻訳OFF/ON、同一ノートの重複要求、未提供と通信失敗、手動再試行、言語/アカウント切替時の古い応答を回帰対象とする。
- AQUOSで`CommunityNoteTranslationUiTest`と、noteIdを明示した`LiveCommunityNoteTranslationTest`の4件が成功。実Xの日本語訳を表示して原文との往復、出典保持を確認した。ライブテストは明示的にノートIDを指定した場合だけ実行し、ログに認証情報やノート本文を出さない。
- 両稼働版を更新し、Androidは非debuggable releaseとAPKハッシュ一致、WindowsはJARハッシュ一致・HTTP/HTTPS readyを確認した。Windowsの稼働APIでも実ノートの日本語訳と3件の出典が返ることを確認した。認証・設定は維持した。

## 画像の有限な並び（2026-09-05）

- 画像ビューアは投稿の枚数の範囲だけで移動し、先頭の前に末尾画像、末尾の後に先頭画像を配置しない。Androidの隣接ページとWebのボタン・キーボード・ドラッグのすべてで循環を除去する。
- `MediaViewerDialogTest`で1/2/4枚の前後インデックス、`MediaViewerUiTest`の画像3ケースをAQUOSで実行し、端のスワイプで移動しないこと、2枚の隣接重複がないこと、4枚目から開いて1枚目まで戻れること、リセット・閉じるを確認した。
- Android単体251件・debug/release Lint/ビルド、フロントエンド187件・lint/型/整形/ビルド、Java138件が成功。専用Chromeの390/1440幅×1/2/4枚で端・逆移動・拡大・パン・Escを確認し、実行時エラー0件だった。UIテストはテスト用メディアデータ・fixtureを使用した。
- 両稼働版をバックアップして更新し、Androidは非debuggable releaseの起動とAPKハッシュ一致、WindowsはJARハッシュ一致と再起動後HTTP/HTTPS readyを確認した。認証・設定は維持した。

## 設定の整理（2026-09-05）

- 表示・翻訳・メディアなどのグループから従来の項目を操作でき、補足説明と診断を閉じた初期状態でも設定変更・更新・書き出し・読み込みへ到達できることを確認する。保存競合や取得失敗は説明内へ隠さず表示する。
- Androidは分離前に既存の全設定変更、APK更新状態、診断/API更新・設定転送の3テストを成功させてから`SettingsDialog.kt`へ抽出した。旧画面では画面外の色・言語チップへのタップに依存していたテストをハンドラ検証で固定し、整理後は折返し・ドロップダウンから実クリックへ戻して同じ最終状態を確認する。
- `SettingsOrganizationUiTest`では説明・診断の開閉とエラー時の表示、表示言語/翻訳先それぞれ11言語の選択、メニューを戻るキーで閉じても選択が変わらないことを検証する。`DeckUiTest#settingsCanChangeThemeAndDensity`で全設定変更、`ApkUpdateUiTest`で更新状態別の操作可否を確認する。
- 整理後のAQUOS実機5件、Android単体251件とdebug/release Lint・ビルド、フロントエンド185件とlint/型/整形/ビルド、Java138件が成功。AQUOSのPopup戻るテストはCompose idleだけではOSフォーカスが移る前に送信していたため、WindowManagerの入力先移動を待って実キーを送る形で安定化した。
- Chromeで全19設定の変更と保存・再読込、補足開閉、更新/バックアップの正常・異常系を確認。320/390/768/1440幅、日本語・アラビア語・ウルドゥー語で説明を閉じた状態・全展開の両方に横溢れや実行時エラーがないことを確認した。READMEの設定画像も更新した。
- WindowsとAndroidの稼働配布物をバックアップして更新し、ビルド済み配布物とのSHA-256一致を確認した。Windowsは既存自動起動から再起動してHTTP/HTTPS ready、Androidは非debuggable releaseへ戻して起動を確認した。認証・設定は維持した。

## 本文のない投稿の翻訳ガード（2026-09-05）

- HTTP(S) URLと独立メンションを除いた元本文にUnicode Letterが残らなければ翻訳しない。画像のみ、メンション＋画像URL、空白、絵文字・数字・記号だけの通常ポスト・返信・引用を対象外とする。メンション付き文章、ハッシュタグ、各言語の文字、メールアドレスは除外しない。URL後の全角空白・NBSPで区切られた文章も保持する。
- Androidは`TranslationTextTest`で境界条件、`DeckViewModelTest`で自動要求と手動再試行の両方が上流要求0回のままSKIPPEDになることを確認する。`TranslationGuardUiTest`はAQUOSで成功し、画像付きメンションと引用には要求・過去の失敗表示を出さず、通常本文だけを翻訳候補にすることを確認した。
- 同じガードをWebの`usePostTranslation`へ接続し、引用も含め不要な通信をキュー登録前に除外する。本文を無理に推測しないため、メンション記号のない通常の単語をユーザーIDとみなして削除しない。
- フロントエンド184件、Java138件、Android251件、各lint/型検査/ビルドが成功。専用Chromeの1440/390幅で対象外の要求0・文章ありだけ要求1・画像維持・失敗表示なしを確認した。Chrome/Android実機UIはテスト応答・コールバックで検証し、不要な実X翻訳を発生させていない。
- 両版の稼働物をバックアップして反映し、WindowsはHTTP/HTTPSのreadyとJARハッシュ一致、Androidは起動・非debuggable release・インストール済みAPKハッシュ一致を確認した。認証・設定は維持した。

## 返信を再帰的にたどる（2026-09-05）

- 詳細の返信本文を押して3段階以上進み、選んだ返信が詳細の中心となり、その返信への返信一覧が表示されることを確認する。戻る操作で一段ずつ復帰し、最後に元のカラムへ戻る。
- 返信作成・いいね・引用・画像・プロフィールの操作がカードを開く操作へ誤伝播しないこと、読み込み中や失敗後に別の返信へ移動しても古い取得結果が混ざらないことを確認する。
- Androidは既存の`PostCard`→`DeckViewModel.openPostDetail`→`PostDetailController`で返信内の遷移と履歴に対応している。`RecursiveReplyNavigationTest`をAQUOSで実行し、本文への実タップで123→124→125→126、OSの戻るで逆順復帰、返信作成・いいねの独立動作を確認した。合成応答を使いX上の投稿・反応を変更していない。製品コードの変更は不要で、検証後は元の非debuggable releaseへ復旧しハッシュ一致を確認した。
- Webの返信・引用・祖先への遷移は同じ詳細の履歴へ集約し、戻った際に取得済み返信とスクロール位置を復元する。初回や追加取得の途中で離れた場合は未完了分を取得済みに扱わず再開可能にする。rootポストのデータ更新では深い会話をリセットしない。
- ヘッドレスChromeの1440/390幅で3段階の移動、画像/返信作成画面の開閉、ブラウザの戻る/Esc、親プロフィール画面の維持、スクロール位置450への復帰、横方向にはみ出さないことを確認した。フロントエンド181件とlint/型検査/整形/ビルド、Android実機テストとLint、Java138件が成功。
- Windows稼働JARをバックアップ後に置換して既存自動起動タスクで再起動し、配布物のSHA-256一致とHTTP/HTTPSのready応答を確認した。
- 更新後のWindows実利用データではカラム表示とポスト→詳細の実クリック、実行時エラー0件を確認した。表示済みポストに返信あり候補が見つからず、実データによる返信→返信の追加確認は未実施。合成応答を使ったChrome/Androidの3段階往復の成功とは区別する。

## カラムの先頭移動（2026-09-05）

- 並び順の隣の上向き矢印で、対象カラムの先頭へ移動する。別カラムの位置、トップ／最新の設定を維持し、再取得しないことを確認する。
- Androidの`ColumnScrollTopTest`をAQUOSで実行し、2カラムをそれぞれ下へスクロールして先頭へ戻す操作と連打、他カラムの位置保持、再取得・並び順変更0回を確認した。単体249件・debug/release Lint・APKビルドも成功。修正済み非debuggable releaseの上書き後、実際のカラムでも先頭への復帰を確認した。
- Webはフロントエンド177件とJava138件が成功。実Chromeで1440×900・390×844・320×568の日本語、768×1024のアラビア語、390×844のウルドゥー語を操作し、対象スクロール位置0、他カラムの位置保持、追加通信0、並び順維持を確認。狭幅ではヘッダーを折り返してタイトルとボタンの重なりを防ぐ。
- 両版の稼働配布物を更新し、ビルド済み配布物とのSHA-256一致を確認した。Windowsは既存自動起動タスクで再起動し、HTTP/HTTPSのready応答を確認。Androidは既存署名・認証・設定を維持して非debuggable releaseへ戻した。

## 返信詳細の終端（2026-09-05）

- AQUOS SH-R80Pの実X応答で、返信終端後にも新しいBottom cursorが返る一方、`TimelineTerminateTimeline / Bottom`が含まれることを確認した。修正前は空の追加ページを3回取得してもcursorが変わり続けた。AndroidとJavaの解析は終了指示を優先し、指示順・投稿件数に依存させない。Top終了だけの場合と終了指示のない空ページは継続可能に保つ。
- `PostDetailControllerTest`で追加取得終了、明示再試行、詳細切替・閉じる・並び替え中の古い応答を確認する。`PostDetailPaginationUiTest`で0件・8返信の終端、初回/追加失敗後の再試行、並び替えを操作する。LazyColumnの画面外項目はリストのキーでスクロールしてから確認する。
- `LiveReplyTerminationTest`は保存済みセッションで実Xを読み取り、実Controller/画面へ接続する。有限返信と0件候補を上限付きで探し、末尾スクロール・追加取得操作後の通信回数不変と読み込み表示消失を確認する。実0件候補が見つからない場合はその旨を明示し、実測した空応答構造の合成値によるテストと区別する。ログには件数と終了状態だけを出し、本文・ID・認証情報は出さない。
- 今回はAQUOSで実返信0件と複数返信の両方を確認し、上記実機テスト7件成功。フロントエンド176件、Java138件、Android単体249件、Android debug/release Lintとビルドが成功。ヘッドレスChromeでは390/1440幅で終端・空ページ継続・失敗後再試行の10ケースが成功。依存監査はBun66件・Maven70件・Gradle36件で既知の未撤回脆弱性なし。
- 修正ソースのrelease APKを既存と同じ署名で実機へ上書きし、再起動後のAPK SHA-256一致と非debuggableを確認した。Windowsも既存JARをバックアップして更新・自動起動タスクから再起動し、HTTP/HTTPS両方のready応答と稼働JARのハッシュ一致を確認。稼働APIの実X取得でも0返信・13返信の終端cursorがnullになることを確認した。

```powershell
Set-Location .\android
.\run-aquos-live-tests.ps1 -TestClasses dev.nytweetdeck.android.PostDetailPaginationUiTest,dev.nytweetdeck.android.LiveReplyTerminationTest
```

## 更新ボタン（2026-09-05）

- デスクトップ: 現在版は配布JARのMaven build-infoから取得。同一版・旧版・数値桁上がり・公開順の逆転・不明版・SNAPSHOTをJava回帰テストで確認する。
- フロントエンド: 設定表示時の確認、確認中と最新版の無効化、失敗後の再試行、新版ダウンロード後の無効化をDOMテストで確認する。`verify-ui.ps1`ではヘッドレスChromeの1440px/390pxで同一イベント内の二連続クリックも実行し、新版の開始回数が1、最新版が0になることを確認する。GitHub応答とダウンロードだけを置き換え、外部ファイルを保存しない。
- Android: `ApkUpdateControllerTest`で版比較、重複確認・ダウンロード抑止、設定再表示、通信失敗からの再試行を確認する。`ApkUpdateUiTest`で確認中・最新版・開始後の無効化、新版と失敗時の操作を確認する。
- 実施結果: フロントエンド171件、Java136件、Android単体240件、ヘッドレスChrome UI、AndroidエミュレーターUI 1件が成功。Bun 66パッケージ、Maven 70件、Gradle 36件の監査で既知の未撤回脆弱性なし。
- 接続実機がないため実機でのAPKダウンロード・インストールは未実施。OSのダウンロード完了通知からの上書きインストールは従来経路を維持する。

## X公式Webリファレンスsandbox

公式資産captureのURL許可境界、query・fragment除去、保存名・SHA-256、loopback限定通信を単体テストで確認します。raw CDP付き専用Chromeが起動中の場合はオフラインsandboxも実行し、外部HTTP・HTTPS・WebSocket・FTP遮断、Cookie・Storage空、合成mock投入を確認します。

```powershell
Set-Location .\frontend
bun test scripts/sandbox/x-reference-policy.test.ts scripts/sandbox/offline-sandbox-policy.test.ts scripts/sandbox/x-reference-coverage-catalog.test.ts
bun run sandbox:inventory-x-reference
bun run sandbox:verify-x-offline
bun run sandbox:run-x-url-contract
bun run sandbox:capture-x-surfaces
bun run sandbox:inventory-x-surfaces
bun run sandbox:observe-x-dynamic-matrix
bun run sandbox:observe-x-video
```

ログイン済みcaptureはXへの読み取りアクセスを伴うため、通常のCIと無認証テストでは実行しません。手動観測でも投稿、返信、いいね、リポスト、フォロー等の変更操作を実行せず、capture内にCookie、認証header、HTML、DOM、スクリーンショット、実ポスト本文、ユーザー識別子がないことをmanifestと保存ファイル種別から確認します。既知の代表例だけで全要素対応と判定せず、手動カタログと自動発見inventoryの未分類・未観測・未契約・片方だけ実装・未検証件数を確認します。

意味契約の反映後は、X互換部分だけでなく、任意数のカラム追加・削除・並べ替え・再起動復元、左メニューの常設・追加・削除・並べ替え、複数保存アカウントの前回選択・#1 fallback・切替後のアカウント別カラムを回帰確認します。いずれかを単一フィードまたは単一アカウントへ縮小する変更は不合格です。

## UIの回帰確認

- Androidで同種を含む3つ以上の保存済みカラムを起動時に復元し、先頭カラムが表示されることを確認します。通常の再描画では位置が動かず、メニュー切替とカラム追加時は対象カラムへ移動することも確認します。
  - `DeckInitialPositionTest`で遅延復元、再描画、メニュー切替、4つ目の追加をAndroid API 36の専用エミュレーター上で検証済み（2026-09-05）。実端末は未接続のため未検証。

- メインメニューと第1カラムの間隔を実測し、第1・第2カラム間と同じ幅であることをデスクトップとタブレットで確認します。モバイルを含め、横スクロール後もメニュー側の間隔が消えないことを確認します。
- 「メニューを常に表示」をオフにし、デスクトップでは画面端へのホバー、Androidではサイドから内側または下端から上へのスワイプで一時表示されることを確認します。メニュー内の操作中は表示を維持し、ポインター離脱またはAndroidでの表示から3秒後に収納され、設定をオンへ戻すと時間経過後も常設されることを確認します。
- Androidでメインナビゲーションをサイド／下部へ切り替え、カラム表示領域がそれぞれ横／縦方向に正しく縮み、主要項目がスクロール可能でアカウントと設定が終端に残ることを確認します。自動収納時はサイドから内側／下端から上のジェスチャーだけが対応位置を開くことも確認します。
- フォロー通知を選択すると通知内の全ユーザーが名前と@ユーザー名付きで一覧表示され、識別済みユーザーをプロフィール導線として操作できることを確認します。
- いいね・リポスト・履歴保存を通信中に連続操作してもボタンが無効にならず、画面は最後の操作を即時表示し、必要なMutationだけが順序どおり送られることを確認します。最終Mutation失敗時だけ確定状態へ戻り、途中の失敗が後続意図で相殺される場合は不要なエラーを表示しないことも確認します。
- 再起動後のアクション色は、自動更新OFFで確認します。Androidは保存済み応答が未アクション、最新のX応答がいいね・リポスト済みの状態を用意し、初回表示で両ボタンが現在状態へ変わること、通信失敗時は次回表示で再試行できることを確認します。先頭ページから外れた保存済み投稿も、画面内へ入った時点で詳細を再取得して色と数字を更新します。PC版はバックエンド切断と再接続後、開いたままの画面で先頭ページから外れた投稿も現在状態に合うことを確認します。
- 投稿作成は、PC/Androidとも画像またはGIFを選択してアップロード完了後にメディアIDを投稿へ渡すこと、投票カードの選択肢と期間、絵文字、予約日時の秒変換、場所ID、有料パートナーシップとAI生成フラグを確認します。画像最大4件・GIF1件、投票との非対応組み合わせ、予約の未来日時、アップロード失敗時に公開投稿しないことも確認します。2026-09-27にPCとPixel 10aで未公開の画像・アニメGIF・投票カード作成、現行の`geo/places`形式での場所検索に成功した。Androidの操作テストでも候補選択、投票期間、両開示フラグを確認した。公開ポストや実際の予約投稿を伴う検証は行っていません。
- 追加投稿機能の検証では、フロントエンド225件、Java164件、Android全単体テスト、Android release LintとAPK組み立て、PC版の複数ビューポートでのヘッドレスUI検証、Bun/Maven/Gradle依存監査に成功した。PCの実ブラウザーでも投票・開示・予約の作成パネルを表示し、入力欄とスクロールを確認した。Pixel 10aの作成画面計測テスト2件と未公開メディア・投票カードの実Xテスト1件に成功し、各テスト後は署名付き0.5.1へ復旧した。
- 公開後にv1.8.0 ZIPのSHA-256と同梱JARを検証し、PC稼働先へバックアップ付きで置き換えた。稼働JARは配布物とSHA-256が一致し、HTTP・HTTPSともreadyで、実アカウントの場所候補APIが応答した。Android 0.6.0の署名とSHA-256を検証してPixel 10aへデータ保持でインストールし、versionCode 17・非debuggable・端末APKとのハッシュ一致を確認した。現行の場所検索を含む実Xテスト後も署名付き0.6.0へ復旧し、再度ハッシュ一致と非debuggableを確認した。
- 2026-09-27の修正では、PC版の接続復帰テストを含むフロントエンド221件、Java157件、Androidの全単体テストとrelease Lint、両依存監査、PC版のヘッドレスUI検証に成功した。保存済み投稿が新しい先頭ページから外れても表示時に状態を更新するテスト、詳細の古い状態を新しい会話・詳細応答で置き換えるテストに成功した。Pixel 10aの旧版では指定投稿の一覧で灰色のいいねを再現し、修正版の詳細ではXの現在状態に従ってピンクへ更新されることを目視確認した。PC稼働JARはバックアップ付きで1.7.1へ更新し、配布物ハッシュ一致とHTTP・HTTPS応答、稼働APIで指定投稿のいいね済みフラグ取得を確認した。
- フォロー・ミュート・ブロックは押下直後に個別の完了状態となり、別操作を同時に開始できることを確認します。ミュートまたはブロック成功時は対象ユーザーの投稿とリポストが同じアカウントの全タイムラインから消え、別ユーザーと別アカウントの投稿は残り、失敗時は対象投稿も残ることを確認します。リスト追加・削除の連続操作は最新の表示を保ちながら送信順を維持し、失敗した最新操作だけを戻すことを確認します。
- 設定版1〜7を読み込んでも保存済みカラムが残り、現行版へ原子的に書き換わることを確認します。別画面が先に保存した競合と、保存成功後の応答だけが失われた競合でも、ローカル操作を消失・二重適用しないことを確認します。
- フルサイズ画像を100%未満まで縮小でき、左ボタンを押したまま動かした間だけ画像が移動することを確認します。ボタンを離した移動、ポインターキャンセル、キャプチャ喪失後の移動では表示位置が変わらないことも確認します。
- 複数画像の詳細で左境界へのドラッグが次、右境界へのドラッグが前の画像へ切り替わり、前後ボタン、左右キー、ズーム、リセット、Esc復帰と競合しても正しい画像と倍率へ収束することを確認します。
- デスクトップ版とAndroid版の投稿本文で`&lt;`・`&gt;`・`&amp;`・引用符・10進／16進数値文字参照が実文字へ変換され、未知・不正な文字参照は保持され、`&amp;lt;`が一度の正規化で`<`まで二重展開されないことを確認します。
- A直下のB/C/D、B配下のE、E配下のFを含む返信詳細でB-E-Fが縦線・枝線・インデントとして表示されることを確認します。並び替え、スパム折り畳み、ページ追加、親欠損、自己参照、循環、過深度、LTR/RTL、狭幅でも全返信が有限時間で操作可能なことを確認します。
- 投稿を追加読込したタイムラインの下部から上へ戻り、遅延コンテンツの高さが変化しても読んでいる投稿が飛ばないことを確認します。新着投稿の差し込み後も同じ投稿の画面内位置を維持し、新規投稿通知から先頭へ移動できることを確認します。
- タイムラインカラム上部の「トップ／最新」を切り替え、選択がカラム単位で保存・復元されることを確認します。検索のトップはXの検索ランキングを使い、その他のカラムでは取得済み投稿のエンゲージメント順へ並ぶことを確認します。
- Android設定上部の「フィードを自動更新」（Webでは「タイムラインを自動更新」）をオフにし、定期的なフィード再取得が停止すること、初回読込・手動更新・Liveの反応差分は継続することを確認します。オンへ戻した後は可視カラムだけが適応間隔で再開することを確認します。
- 設定の「翻訳先の言語」を表示言語と別に変更し、投稿の翻訳先だけが変わり、UI文言は表示言語のままであることを確認します。複数画質の動画では既定画質とプレイヤー内の一時選択が反映されることを確認します。
- デスクトップ版の動画で再生・一時停止、シーク、ミュート、音量、ループ、全画面、Picture-in-Pictureを順に操作し、押下やドラッグが動画のピンチ操作や親カラムの並べ替えへ奪われず状態が維持されることを確認します。カラムはヘッダー内の専用ハンドルからだけ並べ替えられ、ポスト詳細の音量スライダーを初期値より下へドラッグしても動画やカラムのゴーストが生成されないこと、初期ミュートからシークまたは音量を直接操作した場合は自動的にミュート解除されることも確認します。動画が再生範囲へ入る前から先読みされ、自動画質の読み込み停止時は再生位置を保ったまま次の低ビットレートへ切り替わることも確認します。
- デスクトップ版とAndroid版でタイムライン、通知、プロフィールに表示済みのポストを詳細で開き、対象ポストが通信完了を待たず即時表示されることを確認します。返信と会話コンテキストは背後で追加され、Android版では対象ポスト取得GraphQLが重複実行されないことも確認します。
- AQUOSではadaptive iconに黒い正方形が残らないこと、自動再生ON/OFFのインライン動画と詳細の手動再生・ループ・ミュートが動作すること、シークと音量の直接操作でミュートが解除されること、同じ動画の再表示でディスクキャッシュが利用されることを確認します。返信カーソル循環が停止し、新規投稿通知が押すまで保持され、リスト候補が専用ダイアログへ即時復元されることも確認します。
- Androidの複数画像で前後画像が画面外に横並びとなり、画像間の境界が画面中央を越える前は現在画像へ戻り、越えた後だけ隣接画像へ切り替わることを確認します。インライン動画と全画面動画ではピンチアウトにより最大4倍まで拡大し、拡大中にパンでき、ピンチインで等倍へ戻ることを確認します。等倍復帰とダブルタップリセット後に表示位置が中央へ戻り、再生・シーク・コントローラ操作と競合しないことも確認します。
- Android実機で端末WebViewのUser-Agentをブラウザ互換へ正規化した後、X公式公開資産から全必須operationを解決できることを専用ライブテストで確認します。失敗時は現在の検証済み定義が置換されず、設定画面の再試行が利用できることも確認します。
- Android設定の「最新版をダウンロード」でGitHub Releases APIへバージョン指定header付きで接続し、draft・prerelease・デスクトップ版release・不正hostのassetを除外して、最新の安定版`android-v*`と完全一致するAPKだけをダウンロードフォルダーへ保存することを確認します。通信失敗とAPK未公開時は失敗表示となり、連打で複数要求を開始しないことも確認します。
- ヘッドレスChrome検証でデスクトップ、タブレット、モバイル、RTLの各表示に横方向のページ溢れがなく、ブラウザコンソールに未処理エラーがないことを確認します。
- デスクトップ設定の「最新版をダウンロード」で、backendがGitHub Releases APIからdraft・prerelease・Android release・不正hostのassetを除外し、最新の安定版`v*`と完全一致する公式ZIPだけをブラウザへ渡すことを確認します。確認中の連打を抑止し、失敗時は設定内へ再試行可能なエラーを表示することも確認します。

## 失敗時の対策

- フロントエンド検証が失敗した場合は、最初に失敗したテスト名と期待値、対象DOMの実測値を確認し、テストを弱めず製品経路を修正します。
- ブラウザ検証が失敗した場合は`target/ui-server-*.log`、`target/ui-server-error-*.log`と生成されたスクリーンショットを確認します。
- ブラウザ検証は既存NyTweetDeckと競合しない空きHTTP/CDPポートと一時設定領域を使用します。明示指定したポートが使用中なら起動前に失敗し、既存プロセスへ接続しないことを確認します。
- 更新後の起動確認に失敗した場合は、統合インストーラーが作成する直前バックアップへ戻し、HTTPとHTTPSの両方が応答する旧版を再起動します。

## Dependabot 自動処理（2026-09-23）

`.github/workflows/dependabot-automation.yml` を actionlint で検査し、PR 用 workflow 名（CI）と一致することを確認する。Dependabot の patch／minor／major かつ全 PR チェック成功の場合だけ取り込み、古い SHA・再失敗は残す。

実際の Dependabot PR がまだない場合、動作経路は未検証として扱う。実 PR 発生後に自動化ジョブ、CI の再試行、マージ結果を確認する。

大量の Dependabot PR により CI 完了より分類が遅れる場合でも、分類後の `workflow_dispatch` が現在の PR 番号と head SHA を照合して再評価する。別の作成者、古い SHA、未完了の CI はマージしない。

## 1.6.2 追補（2026-09-26）

- 定義更新の成功後も汎用通知経路が422だった。Xへ直接突き合わせて`GRAPHQL_VALIDATION_FAILED: must be defined (variable timeline_type)`を確認し、`bundle.Notifications`の`fetchNotifications`から現行値`All`（他にMentions/Priority/Verified/SuperFollowers）を特定して`TimelineQueryFactory`へ追加した。
- 8種別（おすすめ・フォロー中・通知・履歴・トレンド・検索・リスト・ユーザー）を実通信で確認し、CDP実測で9カラム242件・コンソールエラー0・失敗通信0を確認した。

- v1.6.1/v1.6.2をGitHubリリースへ公開し、稼働版（Task Scheduler起動・PID 11860）へv1.6.2相当JARを配置して再起動した。旧JARはapp配下へbak退避した。

## Android 0.4.1（2026-09-26）

- Android版も同型の3件（同梱ID失効・`timeline_type`不足・定義更新の匿名取得）を抱えていた。同梱定義はデスクトップ版と`src/main/resources/x-api/`を共有するため更新済み。残り2件をAndroid側に移植した。
- `testDebugUnitTest` 279件全合格、`lintDebug`・`assembleDebug`成功。AQUOS実機への反映・検証は端末未接続のため未実施（所有者の選択で後回し、Pixel 10aは別タスク用のため不使用）。CIのandroid-releaseで署名済みAPKを公開した。


## CI失敗の修正（2026-09-26）

- 同梱`web-current.json`更新後の2件のCI（Android verify）が`XApiProfileTest.desktopWebProfileIsAcceptedByAndroidClient`の旧queryId期待値で失敗した。期待値を現行IDへ更新した修正コミットでCIは全成功に戻った。追加のコード修正は不要だった。

## Androidログイン取得の調査（2026-09-26）

- データ消去後のログイン取得失敗は、検証用の`UserByRestId`まで失効IDだったことが原因と判断した。Bearer取得チェーンは現行資産で動作確認済みで、Cookie方式（auth_token/ct0/twid）もデスクトップ版と同一で変更なし。0.4.1の同梱定義で解消する。署名済みAPKは`android-v0.4.1`に公開済み。0.4.1で再ログインして確認する。

## 署名生成の復旧（2026-09-26）

- ログイン完了後の検証失敗は、検証IDだけでなく署名（`X-Client-Transaction-Id`）生成の失敗も原因だった。署名素材の取得元がログイン必須化で307になり、Androidでは全GraphQL・デスクトップでは投稿系が止まっていた。実セッションの一時プローブで署名生成と`UserByRestId`のHTTP 200を確認した（プローブは削除済み、秘密情報は残していない）。
- 両面とも保存済みセッションで取得するよう修正した。デスクトップ155件・Android 280件の単体テスト全合格、`lintDebug`成功。

- デスクトップ稼働版へ1.6.3相当JARを配置して再起動し、定義更新の成功と通知を含むタイムラインの応答を確認した。

## ログイン検証の復旧（2026-09-27）

- 0.4.2でも検証失敗が続いた。保存先だけを見る方式では、検証時点の未保存セッションを署名生成に使えない欠陥があった。`PendingWebSessionProvider`で検証中のみ差し出し、終了後に必ず戻す。単体284件全合格、`lintDebug`成功。

- デスクトップ版のログイン経路も点検した。検証はCookieとDOMだけでGraphQLや署名を使わないため同型欠陥はなし。署名サービスの取得先URIを注入可能にしてセッション取得の回帰テストを追加した（動作変更なし、再リリース不要）。

## 動画・選択・先読み機能（2026-09-27）

- デスクトップ`bun test` 220件、`tsc`、`biome lint`全合格。Android単体290件全合格、`lintDebug`・`assembleDebug`成功。
- 全画面はCDP実測でスタイル適用時の全面表示を確認し、状態駆動のインラインスタイルで保証した（headlessではFullscreen API自体が許可されず起動確認は不可）。
- トレンド絞り込みは両版とも既存機能のため実装せず、両版のテストで動作を固定した。

## 2026-10-05: GitHub受付・READMEの整備（公開前）

- 比較元: `d7cd343464021efa94718f5d7a9cfe8fb660661c`（`main`）。
- 受付フォーム 2 件のYAML構造、重複キー・ID、入力型、選択肢、予約ファイル名を一括検査し、エラー0件。
- 既存の固有質問・入力例・必須条件を原文と照合。READMEのリンク・画像・コマンド・条件を確認し、裏付けがある誤記だけを訂正した。
- 既存のCI、Dependabot、labeler、ライセンスのファイル内容は比較元から変更していない。
- 製品のビルド・インストール・実機操作、GitHub上のフォーム表示、公開後CIは今回の静的検証に含めない。公開後に実際の受付表示と必要ラベルの適用を確認する。

## 2026-10-05: Jackson依存監査の修復

- 現在のPR #13はマージ済みで、既定ブランチ `a4a4f05af464f2628981775db4c9af63148bbdab` のCI run `37323221136` はMaven監査で失敗していた。失敗対象は `tools.jackson.core:jackson-core` / `jackson-databind` 3.1.5、未撤回GHSA7件。
- GitHub Advisory APIの各修正版範囲とMaven CentralのBOM/core/databind 3.1.7 POMを再取得し、全7件を修復する同系列のBOMを `pom.xml` の `jackson-bom.version` で指定した。監査スクリプト・閾値・既存CIは変更していない。
- 修復後の `mvn verify` とJDK17 `mvn clean verify` はJava17 bytecodeの製品テスト164件、ビルド・JAR生成で成功。`scripts/audit-maven.ps1` はMaven依存70件の既知の未撤回脆弱性0件を確認した。
- frontendは `bun run lint`（既存CSS警告10件）、`bun run format:check`、`bun run type-check`、225件のテストで成功。`bun audit` は66依存の脆弱性0件。Windows隔離コピーにGitのCRLF変換があったため、既存のfrontendファイルをGit blobと同じLFで再取得して検証した。実ソースの整形差分は作っていない。
- `scripts/verify-ui.ps1` は新JAR・独立設定・独立Chromeで梱包UIを検証し、代表ビューポートのDOMと画像を取得した。認証情報を用いる実Xへの投稿や稼働版の差し替えはこの隔離検証に含めない。
- JDK21とJDK25でも各164件のテストが成功し、再実行したMaven監査は70依存・0件だった。元ユーザーcheckoutを保全する今回の指示に従い、稼働中の配布物とAndroid端末は変更していない。GitHub反映と稼働版反映を区別する。

## 2026-10-20: Dependabot 月末一括処理

- `.github/dependabot.yml` は毎月28日00:00、`.github/workflows/dependabot-automation.yml` は同日18:00（いずれも `Asia/Tokyo`）に設定した。呼び出し先は検証済み共通 workflow の固定 SHA とし、現在の head SHA、Dependabot の資格状態、全 PR チェック成功を merge 前に再確認する。
- YAML 構文、変更差分、空白エラーをローカルで検査した。実際の月末 schedule と Dependabot PR の merge 経路は、次回の毎月28日実行で確認する。
