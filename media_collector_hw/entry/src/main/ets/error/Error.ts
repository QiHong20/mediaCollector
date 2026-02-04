export class PlayerError extends Error {
  code: number;

  constructor(message: string, code: number) {
    super(message);
    this.code = code;
    // 在 ArkTS 中，可能需要手动设置 name（可选）
    this.name = 'PlayerError';
  }
}

// 不支持的视频格式
export class UnsupportedVideoTypeError extends PlayerError {
  constructor() {
    super(`不支持的视频类型`, 1001);
    this.name = 'UnsupportedVideoTypeError';
  }
}

