// 设备检测工具函数
// 通过userAgent判断设备类型
export const deviceDetect = () => {
  const ua = navigator.userAgent || navigator.vendor || window.opera;
  
  // 判断是否为移动设备
  const isMobile = (
    /android/i.test(ua) || // Android设备
    /iPad|iPhone|iPod/.test(ua) && !window.MSStream || // iOS设备
    /BlackBerry|BB|PlayBook/.test(ua) || // 黑莓设备
    /IEMobile|Windows Phone|WPDesktop/.test(ua) || // Windows Phone
    /webOS|hpwOS/.test(ua) || // webOS
    /Kindle|Silk|KFTT|KFOT|KFJWI|KFJWA|KFAPW|KFAP4|KFASWI|KFAS4|KFAUWI|KFAU4|KFARWI|KFASWI|KFSAWI|KFSA4/.test(ua) || // Kindle
    /GT-P1000/.test(ua) || // Galaxy Tab
    /LGE Nexus 5X/.test(ua) || // Nexus 5X
    /LGE Nexus 6P/.test(ua) || // Nexus 6P
    /Mobile|mobile|Tablet|tablet/.test(ua) // 通用移动/平板标识
  );
  
  // 判断是否为平板设备
  const isTablet = (
    /iPad/.test(ua) && !window.MSStream ||
    /Android/.test(ua) && /Tablet|tablet/.test(ua) ||
    /Kindle|Silk|KFTT|KFOT|KFJWI|KFJWA|KFAPW|KFAP4|KFASWI|KFAS4|KFAUWI|KFAU4|KFARWI|KFASWI|KFSAWI|KFSA4/.test(ua)
  );
  
  // 判断是否为PC设备
  const isPc = !isMobile;
  
  // 获取设备类型
  let deviceType = 'pc';
  if (isTablet) {
    deviceType = 'tablet';
  } else if (isMobile) {
    deviceType = 'mobile';
  }
  
  // 获取操作系统信息
  let os = 'unknown';
  if (/Windows/.test(ua)) {
    os = 'windows';
  } else if (/Mac OS X/.test(ua)) {
    os = 'macos';
  } else if (/Linux/.test(ua)) {
    os = 'linux';
  } else if (/Android/.test(ua)) {
    os = 'android';
  } else if (/iPad|iPhone|iPod/.test(ua) && !window.MSStream) {
    os = 'ios';
  }
  
  // 获取浏览器信息
  let browser = 'unknown';
  if (/Chrome/.test(ua) && /Google Inc/.test(navigator.vendor)) {
    browser = 'chrome';
  } else if (/Safari/.test(ua) && /Apple Computer/.test(navigator.vendor)) {
    browser = 'safari';
  } else if (/Firefox/.test(ua)) {
    browser = 'firefox';
  } else if (/MSIE|Trident/.test(ua)) {
    browser = 'ie';
  } else if (/Edge/.test(ua)) {
    browser = 'edge';
  }
  
  return {
    isMobile,
    isTablet,
    isPc,
    deviceType,
    os,
    browser,
    userAgent: ua
  };
};

// 获取当前设备信息
export const currentDevice = deviceDetect();

// 监听窗口大小变化，更新设备信息
export const updateDeviceInfo = () => {
  return deviceDetect();
};
