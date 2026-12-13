const { app, BrowserWindow } = require('electron')
const path = require('path')
const { spawn } = require('child_process')
const fs = require('fs')

let mainWindow = null
let backendProcess = null

const isDev = !app.isPackaged && process.env.VITE_DEV_SERVER_URL

function getBackendJarPath() {
  const packagedJar = path.resolve(process.resourcesPath, 'backend/resume-backend.jar')
  if (app.isPackaged && fs.existsSync(packagedJar)) {
    return packagedJar
  }
  // 未打包（npx electron .）时回退到仓库里的构建产物
  return path.resolve(__dirname, '../../backend/target/resume-backend.jar')
}

function getJavaPath() {
  if (process.platform === 'win32') {
    return 'java.exe'
  }
  return 'java'
}

function startBackend() {
  return new Promise((resolve, reject) => {
    const jarPath = getBackendJarPath()

    if (!fs.existsSync(jarPath)) {
      console.error('[Electron] 后端 jar 不存在:', jarPath)
      resolve()
      return
    }

    const javaPath = getJavaPath()
    console.log('[Electron] 启动后端:', javaPath, '-jar', jarPath)

    // 打包后不能依赖启动目录：显式指定数据目录、上传目录与端口，
    // 保证桌面端和命令行启动的后端用的是同一份数据。
    const appDataDir = path.join(app.getPath('appData'), 'com.resume.app')
    const uploadDir = path.join(appDataDir, 'uploads')
    try {
      fs.mkdirSync(path.join(appDataDir, 'data'), { recursive: true })
      fs.mkdirSync(uploadDir, { recursive: true })
    } catch (err) {
      console.error('[Electron] 创建数据目录失败:', err.message)
    }

    backendProcess = spawn(javaPath, ['-jar', jarPath], {
      stdio: 'pipe',
      windowsHide: true,
      cwd: appDataDir,
      env: {
        ...process.env,
        SERVER_PORT: '8081',
        SPRING_PROFILES_ACTIVE: 'default',
        UPLOAD_DIR: uploadDir,
        SPRING_DATASOURCE_URL:
          'jdbc:h2:file:' + path.join(appDataDir, 'data', 'resume') +
          ';MODE=MySQL;DATABASE_TO_LOWER=TRUE;CASE_INSENSITIVE_IDENTIFIERS=TRUE;AUTO_RECONNECT=TRUE;NON_KEYWORDS=USER'
      }
    })

    let ready = false
    let output = ''

    const checkReady = (data) => {
      output += data.toString()
      process.stdout.write(data)
      if (!ready && (output.includes('Started ResumeApplication') || output.includes('Started') || output.includes('Tomcat started') || output.includes('Netty started'))) {
        ready = true
        console.log('[Electron] 后端已启动')
        resolve()
      }
    }

    backendProcess.stdout.on('data', checkReady)
    backendProcess.stderr.on('data', checkReady)

    backendProcess.on('error', (err) => {
      console.error('[Electron] 后端启动失败:', err.message)
      resolve()
    })

    backendProcess.on('close', (code) => {
      console.log('[Electron] 后端进程退出, code:', code)
    })

    setTimeout(() => {
      if (!ready) {
        console.log('[Electron] 等待后端超时, 继续启动前端')
        resolve()
      }
    }, 15000)
  })
}

function createWindow() {
  mainWindow = new BrowserWindow({
    width: 1280,
    height: 800,
    minWidth: 1024,
    minHeight: 700,
    title: '个人简历',
    icon: app.isPackaged
      ? path.join(process.resourcesPath, 'icon.png')
      : path.join(__dirname, '../build/icon.png'),
    webPreferences: {
      nodeIntegration: false,
      contextIsolation: true,
      // 页面以 file:// 加载，ES module 需要放开同源校验
      webSecurity: false
    }
  })

  mainWindow.setMenuBarVisibility(false)

  mainWindow.webContents.on('did-fail-load', (event, code, desc, url) => {
    console.error('[Electron] 页面加载失败:', code, desc, url)
  })

  mainWindow.webContents.on('did-finish-load', async () => {
    try {
      const text = await mainWindow.webContents.executeJavaScript('document.body.innerText.slice(0, 60)')
      console.log('[Electron] 页面已渲染:', JSON.stringify(text))
    } catch (err) {
      console.error('[Electron] 读取页面内容失败:', err.message)
    }
  })

  if (isDev) {
    mainWindow.loadURL('http://localhost:5175')
  } else {
    mainWindow.loadFile(path.join(__dirname, '../dist/index.html'))
  }

  mainWindow.on('closed', () => {
    mainWindow = null
  })
}

function killBackend() {
  if (backendProcess) {
    console.log('[Electron] 关闭后端进程')
    try {
      backendProcess.kill('SIGTERM')
      setTimeout(() => {
        try { backendProcess.kill('SIGKILL') } catch (e) {}
      }, 2000)
    } catch (e) {
      console.error('[Electron] 关闭后端失败:', e.message)
    }
    backendProcess = null
  }
}

app.on('ready', async () => {
  await startBackend()
  setTimeout(() => {
    createWindow()
  }, 1000)
})

app.on('window-all-closed', () => {
  killBackend()
  if (process.platform !== 'darwin') {
    app.quit()
  }
})

app.on('activate', () => {
  if (BrowserWindow.getAllWindows().length === 0) {
    createWindow()
  }
})

app.on('before-quit', () => {
  killBackend()
})