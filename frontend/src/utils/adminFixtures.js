// ========== 管理员 Mock 数据 ==========

const mockAdminUserList = [
  { userId: 1, username: 'qiuting', nickname: '秋婷', userType: '青年', phone: '138****0001', createdAt: '2026-01-15 10:00:00', lastLoginAt: '2026-04-19 14:30:00', guardianPhone: '', progress: { completed: 5, total: 10 }, status: 'active' },
  { userId: 2, username: 'wanglao', nickname: '王大爷', userType: '老年', phone: '139****0002', createdAt: '2026-02-20 08:30:00', lastLoginAt: '2026-04-18 09:00:00', guardianPhone: '138****9021', progress: { completed: 2, total: 10 }, status: 'active' },
  { userId: 3, username: 'xiaoming', nickname: '小明', userType: '小孩', phone: '137****0003', createdAt: '2026-03-10 16:00:00', lastLoginAt: '2026-04-17 18:00:00', guardianPhone: '136****8888', progress: { completed: 7, total: 10 }, status: 'active' },
  { userId: 4, username: 'zhangsan', nickname: '张三', userType: '青年', phone: '135****0004', createdAt: '2026-03-25 12:00:00', lastLoginAt: '2026-04-10 10:00:00', guardianPhone: '', progress: { completed: 0, total: 10 }, status: 'disabled' },
  { userId: 5, username: 'lisi', nickname: '李四', userType: '老年', phone: '133****0005', createdAt: '2026-04-01 09:00:00', lastLoginAt: '2026-04-19 20:00:00', guardianPhone: '132****7777', progress: { completed: 3, total: 10 }, status: 'active' },
  { userId: 6, username: 'xiaohong', nickname: '小红', userType: '小孩', phone: '131****0006', createdAt: '2026-04-05 14:00:00', lastLoginAt: '2026-04-16 11:00:00', guardianPhone: '130****6666', progress: { completed: 8, total: 10 }, status: 'active' }
]

const mockAdminUserStats = { totalUsers: 1286, activeUsers: 358, newUsers: 42, unreadMessages: 67 }

const mockAdminUserDetail = {
  userId: 1, username: 'qiuting', nickname: '秋婷', avatar: '', phone: '13800000001', userType: '青年', createdAt: '2026-01-15 10:00:00',
  analysisRecords: { totalCount: 18, highRisk: 3, mediumRisk: 8, lowRisk: 7 },
  feedbackRecords: [{ feedbackId: 1, type: '建议', content: '希望增加语音识别功能', status: '已处理', createdAt: '2026-03-20 10:00:00' }],
  operationLogs: [{ logId: 1, action: '修改昵称', operator: '管理员', createdAt: '2026-04-01 09:00:00' }],
  guardian: null,
  learningRecords: [
    { courseId: 1, courseName: '公检法安全账户转账', completedAt: '2026-03-25 14:00:00', wrongCount: 2 },
    { courseId: 2, courseName: '刷单任务升级连环套', completedAt: '2026-04-10 16:00:00', wrongCount: 0 }
  ]
}

const mockDashboardStats = { totalAnalysis: 8562, todayAnalysis: 127, courseCompletionRate: 68.5, avgStudyDuration: 45, feedbackProcessRate: 82.3, userGrowthRate: 12.6 }

const mockAnalysisTrendDates = Array.from({ length: 30 }, (_, i) => { const d = new Date('2026-03-22'); d.setDate(d.getDate() + i); return d.toISOString().slice(0, 10) })
const mockAnalysisTrendCounts = [120, 135, 98, 142, 156, 110, 88, 130, 145, 160, 175, 128, 99, 140, 155, 168, 180, 125, 105, 150, 162, 178, 190, 135, 112, 148, 158, 172, 185, 127]
const mockSafetyScores = [72, 73, 71, 74, 75, 76, 74, 77, 78, 76, 79, 80, 78, 81, 82, 80, 83, 84, 82, 85, 84, 86, 85, 87, 86, 88, 87, 89, 88, 90]

const covers = import.meta.glob('../assets/personal_learning_covers/*/*', { eager: true, import: 'default', query: '?url' })
const buildCoverPath = (folder, fileName) => {
  const path = `../assets/personal_learning_covers/${folder}/${fileName}`
  return covers[path] || covers[path.replace(/\.[^.]+$/, '.webp')] || ''
}

const adminCourseSeed = [
  {
    category: '贷款征信类', folder: 'LoanPage', targetAudience: ['青年', '全部'], titles: [
      '贷款免押金？先交钱是坑',
      '账户冻结解冻费骗局',
      '花钱洗白征信？别上当',
      '注销校园贷客服来电',
      '预付利息低息贷款',
      '求职诈骗：高薪兼职、先交费？全是套路'
    ],
    covers: ['1.jpg', '2.jpg', '3.png', '4.png', '5.png', '6.jpeg']
  },
  {
    category: '技术入侵类', folder: 'TechPage', targetAudience: ['全部'], titles: [
      '邮件附件藏病毒',
      '仿冒官网钓鱼',
      '改号冒充官方客服',
      '恶意APP偷隐私',
      '手机卡复制监听骗局',
      '扫码领奖跳病毒',
      '仿冒APP、一手消息？装了就上当',
      '免费WiFi窃密码？连了就中招'
    ],
    covers: ['1.png', '2.jpg', '3.jpg', '4.webp', '5.png', '6.png', '7.jpg', '8.png']
  },
  {
    category: '交易消费类', folder: 'TradePage', targetAudience: ['青年', '全部'], titles: [
      '高收低租、长收短租？租房中介的圈套',
      '游戏账号假交易',
      '低价机票补差价',
      '一房二租收全年租金',
      '藏品鉴定先交费',
      '积分兑换补差价链接',
      '假客服、十倍退款？骗你验证码'
    ],
    covers: ['1.jpg', '2.png', '3.png', '4.jpg', '5.jpg', '6.png', '7.jpg']
  },
  {
    category: '冒充身份类', folder: 'IdentityPage', targetAudience: ['老年', '全部'], titles: [
      '公检法安全账户转账',
      '领导微信让垫资',
      '老友借钱猜猜我是谁',
      '老师发奖学金要先验证',
      '医托忽悠、以房养老？全是圈套',
      '假通知书、先交学费？骗你没商量',
      '医保卡套现、虚假报销？违法又坑钱'
    ],
    covers: ['1.png', '2.png', '3.png', '4.png', '5.jpg', '6.png', '7.png']
  },
  {
    category: '情感社交类', folder: 'SocialPage', targetAudience: ['青年', '全部'], titles: [
      '网恋带你投资博彩',
      '裸聊敲诈安装APP',
      '网恋装穷卖惨借钱',
      '打错电话加好友谈钱',
      '游戏CP骗皮肤账号',
      '婚恋平台没见面就谈彩礼',
      '交友软件杀猪盘？网恋带你投资是陷阱'
    ],
    covers: ['1.jpg', '2.jpg', '3.jpg', '4.jpg', '5.jpg', '6.jpg', '7.png']
  },
  {
    category: '刷单返现类', folder: 'CashbackPage', targetAudience: ['青年', '小孩', '全部'], titles: [
      '淘宝刷单日入五百',
      '抖音点赞垫付佣金',
      '刷单任务升级连环套',
      '账户冻结交解冻费',
      '宝妈在家兼职刷单',
      '大学生赚学杂费刷单',
      '兼职先交保证金？日结高薪是套路'
    ],
    covers: ['1.jpg', '2.jpg', '3.jpg', '4.jpg', '5.jpg', '6.jpg', '7.jpg']
  },
  {
    category: '投资理财类', folder: 'InvestmentPage', targetAudience: ['老年', '青年', '全部'], titles: [
      '博彩漏洞稳赚？带你下注是杀猪',
      '内幕消息荐股？交会员费就是坑',
      '高息返利、官方背景？非法集资跑路快',
      '字画瓷器升值回购？交评估费就上当',
      '导师带单、稳赚不赔？全是假平台',
      '空气币、虚拟币暴富？提现就封盘',
      '转发抽奖、先交税？中奖是假的'
    ],
    covers: ['1.png', '2.png', '3.png', '4.jpg', '5.jpg', '6.png', '7.jpg']
  }
]

const adminCourseTypes = ['视频', '图文', '互动测验']

const mockCourseList = adminCourseSeed.flatMap((group, groupIndex) =>
  group.titles.map((courseName, index) => {
    const courseId = groupIndex * 10 + index + 1
    const duration = 12 + ((groupIndex + index) % 6) * 6
    const learnerCount = 980 - groupIndex * 90 - index * 23
    return {
      courseId,
      category: group.category,
      cover: buildCoverPath(group.folder, group.covers[index]),
      courseName,
      description: `${courseName}课程内容，帮助用户识别${group.category}中的典型诈骗或风险场景。`,
      targetAudience: group.targetAudience,
      courseType: adminCourseTypes[(groupIndex + index) % adminCourseTypes.length],
      duration,
      learnerCount,
      status: (groupIndex + index) % 5 === 0 ? 'unpublished' : 'published',
      createdAt: `2026-${String((groupIndex % 3) + 1).padStart(2, '0')}-${String(10 + index).padStart(2, '0')}`,
      tags: [group.category.replace('类', ''), '反诈学习', courseName.slice(0, Math.min(6, courseName.length))],
      sortWeight: courseId
    }
  })
)

const getCourseById = (courseId) => mockCourseList.find((item) => item.courseId === Number(courseId)) || mockCourseList[0]

const buildCourseDetail = (courseId) => {
  const course = getCourseById(courseId)
  return {
    courseId: course.courseId,
    courseName: course.courseName,
    description: course.description,
    targetAudience: course.targetAudience,
    courseType: course.courseType,
    category: course.category,
    cover: course.cover,
    tags: course.tags,
    sortWeight: course.sortWeight,
    duration: course.duration,
    chapters: [
      { chapterId: 1, title: '案例引入', type: '视频', content: 'https://example.com/video1.mp4' },
      { chapterId: 2, title: '套路拆解', type: '图文', content: `${course.courseName}常通过话术施压、身份伪装、利益诱导等方式推进诈骗流程，需要重点识别关键词和异常操作要求。` },
      { chapterId: 3, title: '防范测验', type: '测验', questions: [{ questionId: 1, title: `遇到“${course.courseName}”相关情境时，第一步最合理的做法是什么？`, type: '单选', options: ['立即转账或配合操作', '先通过官方渠道核实身份和信息', '向对方提供验证码', '下载对方要求的软件'], answer: 1 }] }
    ],
    quizSettings: { passScore: 80, allowRetake: true, showAnalysis: true }
  }
}

const buildCourseStats = (courseId) => {
  const course = getCourseById(courseId)
  return {
    learnerCount: course.learnerCount,
    completedCount: Math.round(course.learnerCount * 0.72),
    avgDuration: Math.max(8, course.duration - 3),
    favoriteCount: Math.round(course.learnerCount * 0.35),
    totalEnrolled: course.learnerCount
  }
}

const mockFeedbackList = [
  { feedbackId: 1, username: '秋婷', type: '建议', content: '希望增加语音实时识别功能，这样在通话过程中就能及时提醒', attachments: [], createdAt: '2026-04-19 14:30:00', status: 'pending', handler: '' },
  { feedbackId: 2, username: '王大爷', type: '漏报', content: '视频课程加载很慢，经常看到一半就卡住了', attachments: ['screenshot1.png'], createdAt: '2026-04-18 09:00:00', status: 'processing', handler: '管理员A' },
  { feedbackId: 3, username: '小明', type: '误报', content: '识别结果不准确，明明是正常短信却被标记为高风险', attachments: ['screenshot2.png', 'screenshot3.png'], createdAt: '2026-04-17 18:00:00', status: 'resolved', handler: '管理员B' },
  { feedbackId: 4, username: '张三', type: '建议', content: '建议增加暗色模式', attachments: [], createdAt: '2026-04-16 12:00:00', status: 'resolved', handler: '管理员A' },
  { feedbackId: 5, username: '李四', type: '投诉', content: '请问如何修改绑定的手机号？', attachments: [], createdAt: '2026-04-15 20:00:00', status: 'pending', handler: '' }
]

const mockMessageList = [
  { messageId: 1, title: '新课程上线通知', type: '通知', targetScope: '全部用户', sentAt: '2026-04-19 10:00:00', status: '已发送' },
  { messageId: 2, title: '近期高发诈骗预警', type: '提醒', targetScope: '老年用户', sentAt: '2026-04-18 14:00:00', status: '已发送' },
  { messageId: 3, title: '学习进度提醒', type: '提醒', targetScope: '学习进度低于50%', sentAt: '2026-04-20 08:00:00', status: '定时中' },
  { messageId: 4, title: '五一活动通知', type: '活动', targetScope: '全部用户', sentAt: '2026-04-17 09:00:00', status: '已撤回' },
  { messageId: 5, title: '系统维护通知', type: '通知', targetScope: '全部用户', sentAt: '2026-04-16 18:00:00', status: '已发送' }
]

const mockMessageTemplates = [
  { templateId: 1, name: '课程更新提醒', title: '新课程上线通知', content: '亲爱的用户，新课程《{courseName}》已上线，快来学习吧！' },
  { templateId: 2, name: '反诈预警', title: '近期高发诈骗预警', content: '近期"{fraudType}"类诈骗高发，请提高警惕，切勿轻信陌生来电。' },
  { templateId: 3, name: '学习进度提醒', title: '学习进度提醒', content: '您的学习进度为 {progress}%，距离完成还差一点，加油！' }
]

// ========== 路由匹配工具 ==========

/**
 * 简单路径匹配，支持 :param 风格的路径参数
 * 如 '/guardian/unbind/:id' 匹配 '/guardian/unbind/1'
 */
function matchPath(pattern, pathname) {
  const patternParts = pattern.split('/')
  const pathParts = pathname.split('/')
  if (patternParts.length !== pathParts.length) return null
  const params = {}
  for (let i = 0; i < patternParts.length; i++) {
    if (patternParts[i].startsWith(':')) {
      params[patternParts[i].slice(1)] = pathParts[i]
    } else if (patternParts[i] !== pathParts[i]) {
      return null
    }
  }
  return params
}

const routes = [
  // ---- 用户管理 ----
  {
    method: 'GET',
    path: '/admin/users/stats',
    handler: () => ({ code: 200, message: 'success', data: { ...mockAdminUserStats } })
  },
  {
    method: 'GET',
    path: '/admin/users',
    handler: (_body, _params, query) => {
      let list = [...mockAdminUserList]
      const keyword = query?.get('keyword')
      if (keyword) list = list.filter((u) => u.username.includes(keyword) || u.phone.includes(keyword))
      const userType = query?.get('userType')
      if (userType) list = list.filter((u) => u.userType === userType)
      const status = query?.get('status')
      if (status) list = list.filter((u) => u.status === status)
      return { code: 200, message: 'success', data: { total: list.length, list } }
    }
  },
  {
    method: 'GET',
    path: '/admin/users/:userId',
    handler: () => ({ code: 200, message: 'success', data: { ...mockAdminUserDetail } })
  },
  {
    method: 'PUT',
    path: '/admin/users/:userId',
    handler: () => ({ code: 200, message: '修改成功', data: null })
  },
  {
    method: 'PATCH',
    path: '/admin/users/:userId/status',
    handler: () => ({ code: 200, message: '操作成功', data: null })
  },
  {
    method: 'POST',
    path: '/admin/users/:userId/reset-password',
    handler: () => ({ code: 200, message: '密码已重置', data: { newPassword: '(演示)' } })
  },

  // ---- 数据总览 ----
  {
    method: 'GET',
    path: '/admin/dashboard/stats',
    handler: () => ({ code: 200, message: 'success', data: { ...mockDashboardStats } })
  },
  {
    method: 'GET',
    path: '/admin/dashboard/analysis-trend',
    handler: () => ({ code: 200, message: 'success', data: { dates: mockAnalysisTrendDates, counts: mockAnalysisTrendCounts } })
  },
  {
    method: 'GET',
    path: '/admin/dashboard/activity-distribution',
    handler: () => ({ code: 200, message: 'success', data: [{ type: '老年', duration: 1200 }, { type: '小孩', duration: 1800 }, { type: '青年', duration: 2500 }] })
  },
  {
    method: 'GET',
    path: '/admin/dashboard/course-ranking',
    handler: () => ({
      code: 200, message: 'success',
      data: [...mockCourseList]
        .sort((left, right) => right.learnerCount - left.learnerCount)
        .slice(0, 10)
        .map((item) => ({ courseName: item.courseName, learnerCount: item.learnerCount }))
    })
  },
  {
    method: 'GET',
    path: '/admin/dashboard/safety-score-trend',
    handler: () => ({ code: 200, message: 'success', data: { dates: mockAnalysisTrendDates, scores: mockSafetyScores } })
  },
  {
    method: 'GET',
    path: '/admin/dashboard/analysis-records',
    handler: () => ({
      code: 200, message: 'success',
      data: { total: 3, list: [
        { recordId: 1, username: '秋婷', type: '诈骗电话', riskLevel: 'HIGH', createdAt: '2026-04-19 14:30:00' },
        { recordId: 2, username: '王大爷', type: '钓鱼网站', riskLevel: 'MEDIUM', createdAt: '2026-04-18 09:00:00' },
        { recordId: 3, username: '小明', type: '诈骗短信', riskLevel: 'LOW', createdAt: '2026-04-17 18:00:00' }
      ]}
    })
  },
  {
    method: 'GET',
    path: '/admin/dashboard/study-records',
    handler: () => ({
      code: 200, message: 'success',
      data: { total: 3, list: [
        { recordId: 1, username: '秋婷', courseName: getCourseById(31).courseName, status: '已完成', duration: 28, completedAt: '2026-03-25 14:00:00' },
        { recordId: 2, username: '王大爷', courseName: getCourseById(61).courseName, status: '学习中', duration: 10, completedAt: '' },
        { recordId: 3, username: '小红', courseName: getCourseById(4).courseName, status: '已完成', duration: 18, completedAt: '2026-04-10 16:00:00' }
      ]}
    })
  },

  // ---- 课程管理 ----
  {
    method: 'GET',
    path: '/admin/courses',
    handler: () => ({ code: 200, message: 'success', data: { total: mockCourseList.length, list: mockCourseList } })
  },
  {
    method: 'GET',
    path: '/admin/courses/:courseId',
    handler: (_body, params) => ({ code: 200, message: 'success', data: buildCourseDetail(params.courseId) })
  },
  {
    method: 'POST',
    path: '/admin/courses',
    handler: () => ({ code: 200, message: '创建成功', data: { courseId: Date.now() } })
  },
  {
    method: 'PUT',
    path: '/admin/courses/:courseId',
    handler: () => ({ code: 200, message: '修改成功', data: null })
  },
  {
    method: 'DELETE',
    path: '/admin/courses/:courseId',
    handler: () => ({ code: 200, message: '删除成功', data: null })
  },
  {
    method: 'PATCH',
    path: '/admin/courses/:courseId/status',
    handler: () => ({ code: 200, message: '操作成功', data: null })
  },
  {
    method: 'GET',
    path: '/admin/courses/:courseId/stats',
    handler: (_body, params) => ({ code: 200, message: 'success', data: buildCourseStats(params.courseId) })
  },

  // ---- 用户反馈 ----
  {
    method: 'GET',
    path: '/admin/feedback/stats',
    handler: () => ({
      code: 200, message: 'success',
      data: {
        trend: { dates: ['04-14', '04-15', '04-16', '04-17', '04-18', '04-19', '04-20'], counts: [12, 8, 15, 10, 18, 14, 9] },
        typeDistribution: [{ type: '建议', count: 45 }, { type: '问题', count: 32 }, { type: '投诉', count: 18 }, { type: '其他', count: 11 }],
        avgProcessTime: 4.5
      }
    })
  },
  {
    method: 'GET',
    path: '/admin/feedback/trend',
    handler: () => {
      const dates = Array.from({ length: 30 }, (_, i) => { const d = new Date(); d.setDate(d.getDate() - 29 + i); return d.toISOString().slice(5, 10) })
      const counts = dates.map(() => Math.floor(Math.random() * 20 + 5))
      return { code: 200, message: 'success', data: { dates, counts } }
    }
  },
  {
    method: 'GET',
    path: '/admin/feedback/type-distribution',
    handler: () => ({ code: 200, message: 'success', data: [
      { name: '误报', value: 35 }, { name: '漏报', value: 25 }, { name: '建议', value: 28 }, { name: '投诉', value: 12 }
    ]})
  },
  {
    method: 'GET',
    path: '/admin/feedback/process-rate',
    handler: () => ({ code: 200, message: 'success', data: { rate: 78.5 } })
  },
  {
    method: 'GET',
    path: '/admin/feedback',
    handler: () => ({ code: 200, message: 'success', data: { total: mockFeedbackList.length, list: mockFeedbackList } })
  },
  {
    method: 'GET',
    path: '/admin/feedback/:feedbackId',
    handler: (_body, params) => {
      const item = mockFeedbackList.find((f) => f.feedbackId === Number(params.feedbackId)) || mockFeedbackList[0]
      return { code: 200, message: 'success', data: { ...item, isFaq: false, replies: [] } }
    }
  },
  {
    method: 'POST',
    path: '/admin/feedback/:feedbackId/reply',
    handler: () => ({ code: 200, message: '回复成功', data: { replyId: Date.now(), createdAt: new Date().toLocaleString('zh-CN') } })
  },
  {
    method: 'PATCH',
    path: '/admin/feedback/:feedbackId/status',
    handler: () => ({ code: 200, message: '状态更新成功', data: null })
  },
  {
    method: 'POST',
    path: '/admin/feedback/:feedbackId/faq',
    handler: () => ({ code: 200, message: '已标记为常见问题', data: null })
  },
  {
    method: 'POST',
    path: '/admin/feedback/:feedbackId/notify',
    handler: () => ({ code: 200, message: '通知已发送', data: null })
  },
  {
    method: 'POST',
    path: '/admin/feedback/:feedbackId/process',
    handler: () => ({ code: 200, message: '处理成功', data: null })
  },

  // ---- 消息推送 ----
  {
    method: 'GET',
    path: '/admin/messages',
    handler: () => ({ code: 200, message: 'success', data: { total: mockMessageList.length, list: mockMessageList } })
  },
  {
    method: 'GET',
    path: '/admin/messages/templates',
    handler: () => ({ code: 200, message: 'success', data: mockMessageTemplates })
  },
  {
    method: 'GET',
    path: '/admin/messages/:messageId',
    handler: (_body, params) => {
      const item = mockMessageList.find((m) => m.messageId === Number(params.messageId)) || mockMessageList[0]
      return { code: 200, message: 'success', data: { ...item, content: '这是消息的详细正文内容。', linkUrl: '', targetDetail: '', sendMethods: ['站内信'] } }
    }
  },
  {
    method: 'POST',
    path: '/admin/messages',
    handler: () => ({ code: 200, message: '发送成功', data: { messageId: Date.now() } })
  },
  {
    method: 'PATCH',
    path: '/admin/messages/:messageId/revoke',
    handler: () => ({ code: 200, message: '撤回成功', data: null })
  },
  {
    method: 'DELETE',
    path: '/admin/messages/:messageId',
    handler: () => ({ code: 200, message: '删除成功', data: null })
  }
]

export function runAdminDemo(method, path, body, query) {
  for (const route of routes) {
    if (route.method !== method) continue
    const params = matchPath(route.path, path)
    if (params) return structuredClone(route.handler(body, params, new URLSearchParams(query)))
  }
  throw new Error('未知演示页面')
}
