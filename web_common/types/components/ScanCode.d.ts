type ScanStatus = '等待扫码' | '正在接收数据' | '扫码完成' | '扫码超时' | '扫码中断'
interface ScanResult {
    result: string
    lastScanTime: string
    scanDuration?: number
    charCount?: number
}