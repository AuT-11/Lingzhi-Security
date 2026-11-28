<template>
  <div class="py-2">
    <div class="mb-6">
      <h2 class="text-2xl font-bold text-on-surface tracking-tight mb-1">冒充身份类</h2>
      <p class="text-sm text-on-surface-variant">识破假冒公检法、领导、客服等身份的诈骗伎俩</p>
    </div>
    <CourseGrid :courses="courses" />
  </div>
</template>

<script setup>
import { reactive } from 'vue'
import CourseGrid from '@/components/CourseGrid.vue'
import cover1 from '@/assets/personal_learning_covers/IdentityPage/1.webp'
import cover2 from '@/assets/personal_learning_covers/IdentityPage/2.webp'
import cover3 from '@/assets/personal_learning_covers/IdentityPage/3.webp'
import cover4 from '@/assets/personal_learning_covers/IdentityPage/4.webp'
import cover5 from '@/assets/personal_learning_covers/IdentityPage/5.jpg'
import cover6 from '@/assets/personal_learning_covers/IdentityPage/6.png'
import cover7 from '@/assets/personal_learning_covers/IdentityPage/7.webp'

const courses = reactive([
  { id: 1, cover: cover1, title: '公检法安全账户转账', desc: '识破冒充公检法要求将资金转入所谓安全账户的经典诈骗话术与施压手段。', tags: ['#冒充公检法', '#安全账户'], collected: false },
  { id: 2, cover: cover2, title: '领导微信让垫资', desc: '识别假冒领导通过微信临时要求转账垫资的骗局，核验身份是关键。', tags: ['#冒充领导', '#垫资转账'], collected: false },
  { id: 3, cover: cover3, title: '老友借钱猜猜我是谁', desc: '拆解冒充老同学老朋友借钱的常见开场和情绪拉近套路。', tags: ['#熟人冒充', '#借钱诈骗'], collected: false },
  { id: 4, cover: cover4, title: '老师发奖学金要先验证', desc: '揭露假冒老师或校方发放奖学金，诱导提供验证码和银行卡信息的诈骗。', tags: ['#校园诈骗', '#验证码'], collected: false },
  { id: 5, cover: cover5, title: '医托忽悠、以房养老？全是圈套', desc: '警惕假借医疗专家和养老项目名义，诱导老人交费或处置房产的复合骗局。', tags: ['#医托骗局', '#以房养老'], collected: false },
  { id: 6, cover: cover6, title: '假通知书、先交学费？骗你没商量', desc: '识别伪造录取通知书和缴费通知，防止学生家长误入提前缴费陷阱。', tags: ['#录取通知书', '#学费诈骗'], collected: false },
  { id: 7, cover: cover7, title: '医保卡套现、虚假报销？违法又坑钱', desc: '揭露以医保卡套现和虚假医疗报销为名的骗局及其潜在违法风险。', tags: ['#医保诈骗', '#虚假报销'], collected: false }
])
</script>

<style lang="scss" scoped>
</style>
