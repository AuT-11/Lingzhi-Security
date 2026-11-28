<template>
  <div class="py-2">
    <div class="mb-6">
      <h2 class="text-2xl font-bold text-on-surface tracking-tight mb-1">投资理财类</h2>
      <p class="text-sm text-on-surface-variant">揭秘虚假理财平台与投资陷阱的运作模式</p>
    </div>
    <CourseGrid :courses="courses" />
  </div>
</template>

<script setup>
import { reactive } from 'vue'
import CourseGrid from '@/components/CourseGrid.vue'
import cover1 from '@/assets/personal_learning_covers/InvestmentPage/1.webp'
import cover2 from '@/assets/personal_learning_covers/InvestmentPage/2.webp'
import cover3 from '@/assets/personal_learning_covers/InvestmentPage/3.webp'
import cover4 from '@/assets/personal_learning_covers/InvestmentPage/4.jpg'
import cover5 from '@/assets/personal_learning_covers/InvestmentPage/5.jpg'
import cover6 from '@/assets/personal_learning_covers/InvestmentPage/6.webp'
import cover7 from '@/assets/personal_learning_covers/InvestmentPage/7.jpg'

const courses = reactive([
  { id: 1, cover: cover1, title: '博彩漏洞稳赚？带你下注是杀猪', desc: '揭露以掌握博彩系统漏洞、稳赚不赔为幌子，诱导下注充值的投资诈骗。', tags: ['#博彩漏洞', '#杀猪盘'], collected: false },
  { id: 2, cover: cover2, title: '内幕消息荐股？交会员费就是坑', desc: '识别所谓内幕消息荐股群和收费会员服务，群内热闹往往只是托在配合演戏。', tags: ['#荐股骗局', '#会员费'], collected: false },
  { id: 3, cover: cover3, title: '高息返利、官方背景？非法集资跑路快', desc: '警惕打着官方背景和高额返利旗号的投资项目，本质常是非法集资。', tags: ['#高息返利', '#非法集资'], collected: false },
  { id: 4, cover: cover4, title: '字画瓷器升值回购？交评估费就上当', desc: '拆解以字画瓷器收藏品升值回购为名，先收评估费、服务费的诈骗套路。', tags: ['#收藏品骗局', '#评估费'], collected: false },
  { id: 5, cover: cover5, title: '导师带单、稳赚不赔？全是假平台', desc: '识别所谓投资导师带单操作的假交易平台，盈利数字只是后台篡改的假象。', tags: ['#导师带单', '#假平台'], collected: false },
  { id: 6, cover: cover6, title: '空气币、虚拟币暴富？提现就封盘', desc: '揭露空气币和虚拟币暴富神话，很多平台允许充值不允许提现。', tags: ['#空气币', '#虚拟币'], collected: false },
  { id: 7, cover: cover7, title: '转发抽奖、先交税？中奖是假的', desc: '分析假中奖通知如何以缴纳税费、手续费为由实施二次收费诈骗。', tags: ['#中奖诈骗', '#先交税'], collected: false }
])
</script>

<style lang="scss" scoped>
</style>
