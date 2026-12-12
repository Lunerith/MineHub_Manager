// 定义实例操作常量
export const INSTANCE_ACTION = {
  START: 'start',
  STOP: 'stop',
  RESTART: 'restart'
} as const

// 定义实例列表布局常量
export const INSTANCE_LAYOUT_MODE = {
  GRID: 'grid',
  PLAIN: 'plain'
} as const

// 定义实例运行状态常量
export const INSTANCE_STATUS = {
  STARTING: 'STARTING',
  STARTED: 'STARTED',
  STOPPING: 'STOPPING',
  STOPPED: 'STOPPED',
  DELETING: 'DELETING',
  ERROR: 'ERROR'
} as const

// 定义实例日志输出流常量
export const INSTANCE_LOG_STREAM = {
  STDOUT: 'stdout',
  STDERR: 'stderr'
} as const

// 定义游戏难度常量
export const INSTANCE_GAME_DIFFICULTY = {
  PEACEFUL: 'PEACEFUL',
  EASY: 'EASY',
  NORMAL: 'NORMAL',
  HARD: 'HARD'
} as const

// 定义游戏模式常量
export const INSTANCE_GAME_MODE = {
  SURVIVAL: 'SURVIVAL',
  CREATIVE: 'CREATIVE',
  ADVENTURE: 'ADVENTURE',
  SPECTATOR: 'SPECTATOR'
} as const
