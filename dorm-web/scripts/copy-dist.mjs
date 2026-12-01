// 将 vite 打包产物 dist 复制到后端静态资源目录，供单体 jar 部署
import { rm, cp, mkdir } from 'node:fs/promises'
import { fileURLToPath } from 'node:url'
import path from 'node:path'

const __dirname = path.dirname(fileURLToPath(import.meta.url))
const root = path.resolve(__dirname, '..')
const distDir = path.join(root, 'dist')
const targets = [
  path.resolve(root, '..', 'dorm-server', 'src', 'main', 'resources', 'static'),
  path.resolve(root, '..', 'dorm-server', 'target', 'classes', 'static')
]

for (const target of targets) {
  await rm(target, { recursive: true, force: true })
  await mkdir(target, { recursive: true })
  await cp(distDir, target, { recursive: true })
  console.log('copied ->', target)
}
