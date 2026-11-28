<template>
  <div class="py-2">
    <div class="mb-6">
      <h2 class="text-2xl font-bold text-on-surface tracking-tight mb-1">交易消费类</h2>
      <p class="text-sm text-on-surface-variant">识别线上交易、二手买卖中的消费欺诈</p>
    </div>
    <CourseGrid :courses="courses" />
  </div>
</template>

<script setup>
import { reactive } from 'vue'
import CourseGrid from '@/components/CourseGrid.vue'
import cover1 from '@/assets/personal_learning_covers/TradePage/1.jpg'
import cover2 from '@/assets/personal_learning_covers/TradePage/2.webp'
import cover3 from '@/assets/personal_learning_covers/TradePage/3.webp'
import cover4 from '@/assets/personal_learning_covers/TradePage/4.jpg'
import cover5 from '@/assets/personal_learning_covers/TradePage/5.jpg'
import cover6 from '@/assets/personal_learning_covers/TradePage/6.webp'
import cover7 from '@/assets/personal_learning_covers/TradePage/7.jpg'

const courses = reactive([
  { id: 1, cover: cover1, title: '高收低租、长收短租？租房中介的圈套', desc: '揭露租房中介高收低租、长收短付模式下的资金池风险和租客房东双重受害局面。', tags: ['#租房陷阱', '#高收低租'], collected: false },
  { id: 2, cover: cover2, title: '游戏账号假交易', desc: '识别游戏账号私下交易中的假平台、假客服与找回骗局。', tags: ['#游戏账号', '#假交易'], collected: false },
  { id: 3, cover: cover3, title: '低价机票补差价', desc: '警惕低价机票或改签退款时以补差价为由诱导转账的骗局。', tags: ['#机票诈骗', '#补差价'], collected: false },
  { id: 4, cover: cover4, title: '一房二租收全年租金', desc: '分析一房二租和一次性收取全年租金的租赁诈骗手法。', tags: ['#一房二租', '#全年租金'], collected: false },
  { id: 5, cover: cover5, title: '藏品鉴定先交费', desc: '揭露收藏品交易中以鉴定、估值、上拍为名先收费的套路。', tags: ['#藏品鉴定', '#先交费'], collected: false },
  { id: 6, cover: cover6, title: '积分兑换补差价链接', desc: '识别冒充官方积分兑换通知，发送补差价链接实施盗刷的诈骗。', tags: ['#积分兑换', '#钓鱼链接'], collected: false },
  { id: 7, cover: cover7, title: '假客服、十倍退款？骗你验证码', desc: '拆解假客服承诺十倍退款，实则套取验证码和银行卡信息的常见套路。', tags: ['#假客服', '#验证码诈骗'], collected: false }
])
</script>

<style lang="scss" scoped>
</style>
