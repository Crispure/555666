# 测试数据库连接
$url = "http://localhost:8082/hotel-share/api/test/db"
Write-Host "测试数据库连接: $url"

try {
    $response = Invoke-WebRequest -Uri $url -UseBasicParsing -ErrorAction Stop
    Write-Host "状态码: $($response.StatusCode)"
    Write-Host "响应内容: $($response.Content)"
} catch {
    Write-Host "错误: $($_.Exception.Message)"
}