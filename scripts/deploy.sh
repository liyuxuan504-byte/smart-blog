#!/bin/bash
# ===================================================
# 云服务器一键部署脚本
# 用法: chmod +x deploy.sh && ./deploy.sh
# ===================================================

set -e

echo "========================================="
echo "  智能博客系统 - 服务器部署脚本"
echo "========================================="

# 1. 安装 Docker (如果未安装)
if ! command -v docker &> /dev/null; then
    echo "[1/6] 安装 Docker..."
    curl -fsSL https://get.docker.com | bash
    sudo systemctl enable docker
    sudo systemctl start docker
else
    echo "[1/6] Docker 已安装 ✓"
fi

# 2. 安装 Docker Compose (如果未安装)
if ! command -v docker-compose &> /dev/null; then
    echo "[2/6] 安装 Docker Compose..."
    sudo curl -L "https://github.com/docker/compose/releases/latest/download/docker-compose-$(uname -s)-$(uname -m)" -o /usr/local/bin/docker-compose
    sudo chmod +x /usr/local/bin/docker-compose
else
    echo "[2/6] Docker Compose 已安装 ✓"
fi

# 3. 配置环境变量
echo "[3/6] 检查环境变量..."
if [ ! -f .env ]; then
    echo "  未找到 .env 文件，从 .env.example 创建..."
    cp .env.example .env
    echo "  ⚠️  请编辑 .env 文件，修改默认密码后重新运行此脚本"
    exit 1
fi
echo "  .env 文件已就绪 ✓"

# 4. 拉取代码
echo "[4/6] 拉取最新代码..."
git pull origin main 2>/dev/null || echo "  (非 Git 仓库，跳过)"

# 5. 构建并启动服务
echo "[5/6] 构建并启动 Docker 服务..."
docker-compose down
docker-compose build --no-cache
docker-compose up -d

# 6. 等待服务就绪
echo "[6/6] 等待服务启动..."
sleep 10

# 检查服务状态
echo ""
echo "========================================="
echo "  服务状态:"
echo "========================================="
docker-compose ps

echo ""
echo "========================================="
echo "  部署完成！访问地址:"
echo "  http://$(curl -s ifconfig.me 2>/dev/null || echo 'your-server-ip')"
echo "========================================="
echo ""
echo "后续步骤:"
echo "  1. 配置域名 DNS 解析到本服务器 IP"
echo "  2. 使用 certbot 申请 SSL 证书:"
echo "     sudo apt install certbot python3-certbot-nginx -y"
echo "     sudo certbot --nginx -d your-domain.com"
echo "  3. 将 nginx/smart-blog.conf 复制到 /etc/nginx/conf.d/"
echo "     sudo cp nginx/smart-blog.conf /etc/nginx/conf.d/"
echo "     sudo nginx -t && sudo systemctl reload nginx"
