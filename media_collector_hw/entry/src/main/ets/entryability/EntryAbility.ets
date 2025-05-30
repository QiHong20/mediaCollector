import { AbilityConstant, UIAbility, Want } from '@kit.AbilityKit';

import { display, window } from '@kit.ArkUI';
import { CommonConstants } from '../common/CommonConstants';
import { HMRouterMgr } from '@hadss/hmrouter';

import { WindowUtils } from '../utils/WindowUtils';
import { WebsocketService } from '../service/WebsocketService';
import { LogConstants } from '../common/LogConstants';
import { hilog } from '@kit.PerformanceAnalysisKit';
import { logError, logInfo } from '../utils/LogUtils';
import { relationalStore } from '@kit.ArkData';
import { HMRouterTransitions } from '@hadss/hmrouter-transitions';
import { AppUtil } from '@pura/harmony-utils';
import { DialogHelper } from '@pura/harmony-dialog/Index';
import { PageConstant } from '../constant/PageConstant';

export default class EntryAbility extends UIAbility {
  private curBp: string = '';
  private color: string = '#F5F5F5';
  private windowStage?: window.WindowStage;

  onNewWant(want: Want, launchParam: AbilityConstant.LaunchParam): void {
    logInfo(LogConstants.system, '%{public}s' + `Ability onNewWant ${JSON.stringify(want)}`);
    //TODO 按照uri等信息跳转具体的页面
    // HMRouterMgr.push({ pageUrl: PageConstant.Search })
  }

  onWindowStageDestroy(): void {
    // Main window is destroyed, release UI related resources
    hilog.info(0x0000, 'testTag', '%{public}s', 'Ability onWindowStageDestroy');

  }

  onForeground(): void {
    // Ability has brought to foreground
    hilog.info(0x0000, 'testTag', '%{public}s', 'Ability onForeground');
    //TODO this.windowStage?.loadContent('pages/Index', (err) => {
    //   if (err.code) {
    //     hilog.error(0x0000, 'testTag', 'Failed to load the content. Cause: %{public}s', JSON.stringify(err) ?? '');
    //     return;
    //   }
    //   hilog.info(0x0000, 'testTag', 'Succeeded in loading the content.');
    // });
  }

  onBackground(): void {
    // Ability has back to background
    hilog.info(0x0000, 'testTag', '%{public}s', 'Ability onBackground');
  }

  onCreate(want: Want, launchParam: AbilityConstant.LaunchParam): void {
    AppUtil.init(this.context);
    logInfo(LogConstants.system, '%{public}s' + `Ability onCreate ${JSON.stringify(want)}`);
    HMRouterMgr.openLog("DEBUG")
    HMRouterMgr.init({
      context: this.context
    })

    DialogHelper.setDefaultConfig((config) => {
      config.uiAbilityContext = this.context;
    })

    // PreferencesUtil.init("media_collector")


  }


  onDestroy(): void {
    hilog.info(0x0000, 'testTag', '%{public}s', 'Ability onDestroy');
  }

  onWindowStageCreate(windowStage: window.WindowStage): void {
    // Main window is created, set main page for this ability
    hilog.info(0x0000, 'testTag', '%{public}s', 'Ability onWindowStageCreate');
    hilog.info(0x0000, 'testTag', '%{public}s', `this.contextfilesDir is ${this.context.cacheDir}`);
    this.windowStage = windowStage
    WindowUtils.init(windowStage)
    //一镜到底
    HMRouterTransitions.init(windowStage);
    WebsocketService.init(this.context.getApplicationContext())
    this.windowInit()

    this.initDb();
    windowStage.loadContent('pages/Index', (err) => {
      if (err.code) {
        hilog.error(0x0000, 'testTag', 'Failed to load the content. Cause: %{public}s', JSON.stringify(err) ?? '');
        return;
      }
      hilog.info(0x0000, 'testTag', 'Succeeded in loading the content.');
    });

  }

  private updateBreakpoint(windowWidth: number): void {
    let windowWidthVp = windowWidth / display.getDefaultDisplaySync().densityPixels;
    let newBp: string = '';
    if (windowWidthVp < CommonConstants.WINDOW_WIDTH_VP_SM) {
      newBp = 'xs';
    } else if (windowWidthVp < CommonConstants.WINDOW_WIDTH_VP_MD) {
      newBp = 'sm'
    } else if (windowWidthVp < CommonConstants.WINDOW_WIDTH_VP_LG) {
      newBp = 'md'
    } else {
      newBp = 'lg'
    }
    if (this.curBp !== newBp) {
      this.curBp = newBp;
      logInfo(LogConstants.system, `currentBreakpoint change : ${this.curBp}`)

      AppStorage.setOrCreate('currentBreakpoint', this.curBp);
    }
  }


  private updateWindowSize(windowClass: window.Window) {
    AppStorage.setOrCreate("windowWidth", px2vp(windowClass.getWindowProperties().windowRect.width))
    AppStorage.setOrCreate("windowHeight", px2vp(windowClass.getWindowProperties().windowRect.height))
    this.updateBreakpoint(windowClass.getWindowProperties().windowRect.width);

  }

  private async windowInit() {
    if (!this.windowStage) {
      return;
    }

    let windowClass: window.Window = this.windowStage.getMainWindowSync();


    await windowClass.setWindowSystemBarProperties({
      statusBarColor: '#00ff00ff',
      navigationBarColor: '#0000ff00',
      statusBarContentColor: "#ffffff",
      isStatusBarLightIcon: true,
      enableStatusBarAnimation: true,
      enableNavigationBarAnimation: true,
    })
    await windowClass.setWindowLayoutFullScreen(true);

    // 2. 设置状态栏隐藏
    await windowClass.setSpecificSystemBarEnabled('status', true, true)
    // 2. 设置导航条隐藏
    await windowClass.setSpecificSystemBarEnabled('navigationIndicator', false, true)

    windowClass.on('windowSizeChange', (windowSize) => {
      this.updateWindowSize(windowClass)
    })
    windowClass.on('avoidAreaChange', (data) => {
      //	表示系统默认区域。一般包括状态栏、导航栏，各设备系统定义可能不同。
      if (data.type === window.AvoidAreaType.TYPE_SYSTEM) {
        WindowUtils.updateStatusNavHeight()
        logInfo(LogConstants.system, `avoidArea Change is ${JSON.stringify(data.area)}`)

      }
      //表示导航条区域。
      else if (data.type == window.AvoidAreaType.TYPE_NAVIGATION_INDICATOR) {
      }
    });
    this.updateWindowSize(windowClass)
    WindowUtils.updateStatusNavHeight()
    WindowUtils.context = getContext(this)
  }

  private initDb() {
    const STORE_CONFIG: relationalStore.StoreConfig = {
      name: 'downloadInfo.db', // 数据库文件名
      securityLevel: relationalStore.SecurityLevel.S1, // 数据库安全级别
      encrypt: false, // 可选参数，指定数据库是否加密，默认不加密
      // customDir: 'customDir/subCustomDir', // 可选参数，数据库自定义路径。数据库将在如下的目录结构中被创建：context.databaseDir + '/rdb/' + customDir，其中context.databaseDir是应用沙箱对应的路径，'/rdb/'表示创建的是关系型数据库，customDir表示自定义的路径。当此参数不填时，默认在本应用沙箱目录下创建RdbStore实例。
      isReadOnly: false // 可选参数，指定数据库是否以只读方式打开。该参数默认为false，表示数据库可读可写。该参数为true时，只允许从数据库读取数据，不允许对数据库进行写操作，否则会返回错误码801。
    };

    // 判断数据库版本，如果不匹配则需进行升降级操作
    // 假设当前数据库版本为3，表结构：EMPLOYEE (NAME, AGE, SALARY, CODES, IDENTITY)
    const SQL_CREATE_TABLE = `

    CREATE TABLE "download_file" (
  "id" INTEGER NOT NULL PRIMARY KEY AUTOINCREMENT,
  "fileName" TEXT,
  "filePath" TEXT,
  "fileSize" INTEGER,
  "status" INTEGER,
  "movieId" INTEGER,
  "tvId" INTEGER,
  "tvSeasonId" INTEGER,
  "tvEpisodeId" INTEGER,
  "movieFileId" INTEGER,
  "cartoonId" INTEGER,
  "cartoonPageId" INTEGER,
  "libraryId" INTEGER,
  "type" INTEGER,
  "taskId" TEXT,
  "downloadTime" INTEGER,
  "downloadedTime" INTEGER,
  "downloadedSize" INTEGER
);

CREATE INDEX "idx_moviefileid"
ON "download_file" (
  "moviefileid"
);

CREATE INDEX "idx_movieid"
ON "download_file" (
  "movieid"
);

CREATE INDEX "idx_taskid"
ON "download_file" (
  "taskid"
);

CREATE INDEX "idx_tvid"
ON "download_file" (
  "tvid"
);


    `; // 建表Sql语句, IDENTITY为bigint类型，sql中指定类型为UNLIMITED INT

    relationalStore.getRdbStore(this.context, STORE_CONFIG, (err, store: relationalStore.RdbStore) => {
      if (err) {
        logError(LogConstants.db, `Failed to get RdbStore. Code:${err.code}, message:${err.message}`);
        return;
      }
      logInfo(LogConstants.db, 'Succeeded in getting RdbStore.');


      // 当数据库创建时，数据库默认版本为0
      if (store.version === 0) {
        store.executeSql(SQL_CREATE_TABLE); // 创建数据表
        logInfo(LogConstants.db, "初始化表成功")
        // 设置数据库的版本，入参为大于0的整数
        store.version = 1;
      }
      //
      // // 如果数据库版本不为0且和当前数据库版本不匹配，需要进行升降级操作
      // // 当数据库存在并假定版本为1时，例应用从某一版本升级到当前版本，数据库需要从1版本升级到2版本
      // if (store.version === 1) {
      //   // version = 1：表结构：EMPLOYEE (NAME, SALARY, CODES, ADDRESS) => version = 2：表结构：EMPLOYEE (NAME, AGE, SALARY, CODES, ADDRESS)
      //   (store as relationalStore.RdbStore).executeSql('ALTER TABLE EMPLOYEE ADD COLUMN AGE INTEGER');
      //   store.version = 2;
      // }
      //
      // // 当数据库存在并假定版本为2时，例应用从某一版本升级到当前版本，数据库需要从2版本升级到3版本
      // if (store.version === 2) {
      //   // version = 2：表结构：EMPLOYEE (NAME, AGE, SALARY, CODES, ADDRESS) => version = 3：表结构：EMPLOYEE (NAME, AGE, SALARY, CODES)
      //   (store as relationalStore.RdbStore).executeSql('ALTER TABLE EMPLOYEE DROP COLUMN ADDRESS TEXT');
      //   store.version = 3;
      // }

      AppStorage.setOrCreate("rdbStore", store)
    });
  }
}

