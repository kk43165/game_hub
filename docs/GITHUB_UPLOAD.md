# GameHub 上传 GitHub 指南

## 准备工作

### 1. 安装 Git

下载地址: https://git-scm.com/download/win

```bash
git --version   # 验证安装
```

### 2. 配置 Git

```bash
git config --global user.name "你的名字"
git config --global user.email "你的邮箱@example.com"
```

### 3. GitHub 账号

访问 https://github.com 注册（如已有可跳过）。

### 4. 配置 GitHub SSH（推荐）

```bash
# 生成 SSH 密钥
ssh-keygen -t ed25519 -C "你的邮箱@example.com"

# 复制公钥到剪贴板
clip < ~/.ssh/id_ed25519.pub

# 到 GitHub → Settings → SSH Keys → New SSH key → 粘贴

# 测试连接
ssh -T git@github.com
```

---

## 一键上传（推荐）

**右键 `upload_to_github.ps1` → 使用 PowerShell 运行**

或在 PowerShell 中执行：
```powershell
cd D:\个人文档\test\gamehub
Set-ExecutionPolicy -Scope CurrentUser RemoteSigned   # 仅首次需要
.\upload_to_github.ps1
```

---

## 手动上传

```powershell
# 进入项目
cd D:\个人文档\test\gamehub

# 初始化 Git
git init
git add .
git commit -m "Initial commit: GameHub"

# 方式 A：使用 GitHub CLI
gh repo create gamehub --public --source=. --push

# 方式 B：手动添加远程仓库
git remote add origin git@github.com:你的用户名/gamehub.git
git branch -M main
git push -u origin main
```

---

## 后续更新

```bash
git add .
git commit -m "描述修改内容"
git push
```

### 提交信息规范

| 前缀 | 说明 |
|------|------|
| `feat:` | 新功能 |
| `fix:` | 修复 bug |
| `docs:` | 文档更新 |
| `style:` | 代码格式 |
| `refactor:` | 重构 |

---

## .gitignore 说明

项目已配置好 `.gitignore`，以下文件不会上传：

- `node_modules/` — 前端依赖（太大）
- `target/` — 后端编译输出
- `database/kaggle_data/` — Kaggle 数据集（太大）
- `.idea/` `.vscode/` — IDE 配置
- `*.log` — 日志文件

---

**最后更新**: 2026-06-15
