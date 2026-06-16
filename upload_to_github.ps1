# GameHub GitHub 上传工具
# 使用方法: 右键 -> 使用 PowerShell 运行

[Console]::OutputEncoding = [System.Text.Encoding]::UTF8
$OutputEncoding = [System.Text.Encoding]::UTF8

Write-Host "========================================" -ForegroundColor Cyan
Write-Host "  GameHub GitHub 上传工具" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""

# 检查 Git
try {
    $gitVersion = git --version 2>&1
    Write-Host "[OK] Git 已安装: $gitVersion" -ForegroundColor Green
} catch {
    Write-Host "[ERROR] 未安装 Git，请先安装 Git" -ForegroundColor Red
    Write-Host "下载地址: https://git-scm.com/download/win" -ForegroundColor Yellow
    Read-Host "按回车退出"
    exit 1
}

# 检查 Git 配置
$gitName = git config user.name 2>&1
$gitEmail = git config user.email 2>&1

if (-not $gitName -or $gitName -eq "") {
    $gitName = Read-Host "请输入你的名字 (Git 用户名)"
    git config --global user.name "$gitName"
}
if (-not $gitEmail -or $gitEmail -eq "") {
    $gitEmail = Read-Host "请输入你的邮箱 (Git 邮箱)"
    git config --global user.email "$gitEmail"
}

Write-Host "[OK] Git 用户: $gitName <$gitEmail>" -ForegroundColor Green
Write-Host ""

# 初始化 Git
Write-Host "[1/5] 初始化 Git 仓库..." -ForegroundColor Cyan
if (-not (Test-Path ".git")) {
    git init
    Write-Host "  -> Git 仓库初始化完成" -ForegroundColor Green
} else {
    Write-Host "  -> Git 仓库已存在" -ForegroundColor Yellow
}
Write-Host ""

# 添加文件
Write-Host "[2/5] 添加文件到暂存区..." -ForegroundColor Cyan
git add .
Write-Host "  -> 文件添加完成" -ForegroundColor Green
Write-Host ""

# 提交
Write-Host "[3/5] 提交到本地仓库..." -ForegroundColor Cyan
$commitMsg = Read-Host "请输入提交信息 (默认: Initial commit)"
if (-not $commitMsg -or $commitMsg -eq "") {
    $commitMsg = "Initial commit: GameHub"
}
git commit -m "$commitMsg"
Write-Host "  -> 提交完成" -ForegroundColor Green
Write-Host ""

# 创建/连接 GitHub 仓库
Write-Host "[4/5] 连接 GitHub 仓库..." -ForegroundColor Cyan
Write-Host ""
Write-Host "请选择操作:" -ForegroundColor Yellow
Write-Host "  1. 我已经创建了 GitHub 仓库，直接推送" -ForegroundColor White
Write-Host "  2. 使用 GitHub CLI 自动创建并推送" -ForegroundColor White
Write-Host ""
$choice = Read-Host "请选择 (1/2)"

if ($choice -eq "1") {
    Write-Host ""
    Write-Host "请在 GitHub 上创建仓库后，复制仓库地址" -ForegroundColor Yellow
    Write-Host "  SSH 格式: git@github.com:用户名/仓库名.git" -ForegroundColor Gray
    Write-Host "  HTTPS 格式: https://github.com/用户名/仓库名.git" -ForegroundColor Gray
    Write-Host ""
    $repoUrl = Read-Host "请粘贴仓库地址"

    # 检查是否已有 remote
    $existingRemote = git remote get-url origin 2>&1
    if ($existingRemote -and $existingRemote -ne "") {
        Write-Host "  -> 更新远程仓库地址..." -ForegroundColor Yellow
        git remote set-url origin "$repoUrl"
    } else {
        git remote add origin "$repoUrl"
    }

    git branch -M main
    git push -u origin main

} elseif ($choice -eq "2") {
    # 检查 GitHub CLI
    try {
        $ghVersion = gh --version 2>&1
        Write-Host "  -> GitHub CLI 已安装" -ForegroundColor Green
    } catch {
        Write-Host "[ERROR] 未安装 GitHub CLI" -ForegroundColor Red
        Write-Host "安装方法: winget install GitHub.cli" -ForegroundColor Yellow
        Write-Host "或访问: https://cli.github.com/" -ForegroundColor Yellow
        Read-Host "按回车退出"
        exit 1
    }

    Write-Host ""
    $repoName = Read-Host "请输入仓库名称 (默认: gamehub)"
    if (-not $repoName -or $repoName -eq "") { $repoName = "gamehub" }

    $repoDesc = Read-Host "请输入仓库描述 (默认: GameHub)"
    if (-not $repoDesc -or $repoDesc -eq "") { $repoDesc = "GameHub" }

    Write-Host ""
    $visibility = Read-Host "仓库是否公开? (y/n, 默认: y)"
    if (-not $visibility -or $visibility -eq "") { $visibility = "y" }

    if ($visibility -eq "y" -or $visibility -eq "Y") {
        gh repo create "$repoName" --public --description "$repoDesc" --source=. --push
    } else {
        gh repo create "$repoName" --private --description "$repoDesc" --source=. --push
    }

} else {
    Write-Host "[ERROR] 无效选择" -ForegroundColor Red
    Read-Host "按回车退出"
    exit 1
}

Write-Host ""
Write-Host "========================================" -ForegroundColor Green
Write-Host "  上传完成!" -ForegroundColor Green
Write-Host "========================================" -ForegroundColor Green
Write-Host ""
Write-Host "提示: 后续更新代码后，运行以下命令推送:" -ForegroundColor Yellow
Write-Host "  git add ." -ForegroundColor Gray
Write-Host '  git commit -m "描述修改内容"' -ForegroundColor Gray
Write-Host "  git push" -ForegroundColor Gray
Write-Host ""
Read-Host "按回车退出"
