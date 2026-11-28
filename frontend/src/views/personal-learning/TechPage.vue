<template>
  <div class="py-2">
    <div class="mb-6">
      <h2 class="text-2xl font-bold text-on-surface tracking-tight mb-1">技术入侵类</h2>
      <p class="text-sm text-on-surface-variant">了解黑客技术手段与数字设备安全防护</p>
    </div>
    <CourseGrid :courses="courses" />
  </div>
</template>

<script setup>
import { reactive } from 'vue'
import CourseGrid from '@/components/CourseGrid.vue'
import cover1 from '@/assets/personal_learning_covers/TechPage/1.webp'
import cover2 from '@/assets/personal_learning_covers/TechPage/2.jpg'
import cover3 from '@/assets/personal_learning_covers/TechPage/3.jpg'
import cover4 from '@/assets/personal_learning_covers/TechPage/4.webp'
import cover5 from '@/assets/personal_learning_covers/TechPage/5.webp'
import cover6 from '@/assets/personal_learning_covers/TechPage/6.webp'
import cover7 from '@/assets/personal_learning_covers/TechPage/7.jpg'
import cover8 from '@/assets/personal_learning_covers/TechPage/8.webp'

const courses = reactive([
  { id: 1, cover: cover1, title: '邮件附件藏病毒', desc: '分析通过伪造公文、快递通知等邮件附件传播木马病毒的攻击手法与防护措施。', tags: ['#钓鱼邮件', '#恶意附件'], collected: false },
  { id: 2, cover: cover2, title: '仿冒官网钓鱼', desc: '识别高度仿真的假冒银行、政务官网，学会核实域名真伪防止账号密码被盗。', tags: ['#仿冒网站', '#钓鱼攻击'], collected: false },
  { id: 3, cover: cover3, title: '改号冒充官方客服', desc: '了解电话改号技术如何让骗子伪装成银行、运营商官方号码实施电信诈骗。', tags: ['#电话改号', '#冒充客服'], collected: false },
  { id: 4, cover: cover4, title: '恶意APP偷隐私', desc: '识别伪装成正版应用的恶意软件，揭露其窃取通讯录、短信验证码的技术路径。', tags: ['#恶意APP', '#隐私窃取'], collected: false },
  { id: 5, cover: cover5, title: '手机卡复制监听骗局', desc: '了解SIM卡复制技术如何让骗子截取短信验证码，防范账户被劫持的关键措施。', tags: ['#SIM克隆', '#账户劫持'], collected: false },
  { id: 6, cover: cover6, title: '扫码领奖跳病毒', desc: '识别在商场、活动中扫描二维码"领奖"实则跳转恶意网页或下载木马的常见套路。', tags: ['#恶意二维码', '#伪装领奖'], collected: false },
  { id: 7, cover: cover7, title: '仿冒APP、一手消息？装了就上当', desc: '揭露仿冒知名平台APP，以掌握内幕消息为诱饵诱导安装，进而盗取账户信息。', tags: ['#山寨APP', '#内幕诱导'], collected: false },
  { id: 8, cover: cover8, title: '免费WiFi窃密码？连了就中招', desc: '分析公共场所免费WiFi热点如何实施中间人攻击，截取用户登录凭据与隐私数据。', tags: ['#免费WiFi', '#中间人攻击'], collected: false }
])
</script>

<style lang="scss" scoped>
</style>
