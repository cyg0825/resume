const { app, BrowserWindow } = require('electron')
const path = require('path')
const { spawn } = require('child_process')
const fs = require('fs')

let mainWindow = null
let backendProcess = null

const isDev = !app.isPackaged

function getBackendJarPath() {
  if (isDev) {
    return path.resolve(__dirname, '../../backend/target/resume-backend.jar')
  }
  return path.resolve(process.resourcesPath, 'backend/resume-backend.jar')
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

    backendProcess = spawn(javaPath, ['-jar', jarPath], {
      stdio: 'pipe',
      windowsHide: true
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
    webPreferences: {
      nodeIntegration: false,
      contextIsolation: true
    }
  })

  mainWindow.setMenuBarVisibility(false)

  if (isDev) {
    mainWindow.loadURL('http://localhost:5173')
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