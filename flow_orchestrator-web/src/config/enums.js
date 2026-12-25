/** 后端 status 枚举穷举映射：中文文案 + Element Plus tag 类型。 */
export const STATUS = {
  RUNNING: { label: '运行中', type: 'primary' },
  COMPLETED: { label: '已完成', type: 'success' },
  REJECTED: { label: '已驳回', type: 'danger' },
  WITHDRAWN: { label: '已撤回', type: 'info' },
  PENDING: { label: '待处理', type: 'primary' },
  CANCELLED: { label: '已取消', type: 'info' },
  TRANSFERRED: { label: '已转办', type: 'warning' },
  DRAFT: { label: '草稿', type: 'info' },
  PUBLISHED: { label: '已发布', type: 'primary' },
  ARCHIVED: { label: '已归档', type: 'info' },
  SUCCESS: { label: '成功', type: 'success' },
  FAILED: { label: '失败', type: 'danger' },
  RETRYING: { label: '重试中', type: 'warning' },
  RESOLVED: { label: '已恢复', type: 'success' },
  DEAD: { label: '已终止', type: 'danger' },
  CONSUMED: { label: '已消费', type: 'success' },
  ACTIVE: { label: '生效中', type: 'primary' },
  EXPIRED: { label: '已过期', type: 'info' },
  REVOKED: { label: '已撤销', type: 'info' },
  PASS: { label: '通过', type: 'success' },
  FAIL: { label: '不通过', type: 'danger' },
  ERROR: { label: '异常', type: 'danger' },
  DONE: { label: '已完成', type: 'success' },
  CURRENT: { label: '当前节点', type: 'primary' }
}

export function statusLabel(code) {
  return STATUS[code]?.label || code || '-'
}
export function statusType(code) {
  return STATUS[code]?.type || 'info'
}
