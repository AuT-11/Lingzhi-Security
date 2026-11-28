<template>
  <div class="py-2">
    <div class="mb-6">
      <h2 class="text-2xl font-bold text-on-surface tracking-tight mb-1">刷单返利类</h2>
      <p class="text-sm text-on-surface-variant">识别虚假兼职、刷单返利的常见诈骗手法</p>
    </div>
    <CourseGrid :courses="courses" />
  </div>
</template>

<script setup>
import { reactive } from 'vue'
import CourseGrid from '@/components/CourseGrid.vue'
import cover1 from '@/assets/personal_learning_covers/CashbackPage/1.jpg'
import cover2 from '@/assets/personal_learning_covers/CashbackPage/2.jpg'
import cover3 from '@/assets/personal_learning_covers/CashbackPage/3.jpg'
import cover4 from '@/assets/personal_learning_covers/CashbackPage/4.jpg'
import cover5 from '@/assets/personal_learning_covers/CashbackPage/5.jpg'
import cover6 from '@/assets/personal_learning_covers/CashbackPage/6.jpg'
import cover7 from '@/assets/personal_learning_covers/CashbackPage/7.jpg'

const courses = reactive([
  { id: 1, cover: cover1, title: '淘宝刷单日入五百', desc: '揭露以淘宝刷单轻松日入数百为诱饵，实则诱导垫资和转账的兼职骗局。', tags: ['#淘宝刷单', '#高薪兼职'], collected: false },
  { id: 2, cover: cover2, title: '抖音点赞垫付佣金', desc: '识别短视频点赞返佣背后的垫付任务骗局，小额返利只是引流手段。', tags: ['#点赞返佣', '#垫付任务'], collected: false },
  { id: 3, cover: cover3, title: '刷单任务升级连环套', desc: '分析刷单任务从小额单升级为连环单后，如何一步步锁死受害人资金。', tags: ['#连环单', '#升级任务'], collected: false },
  { id: 4, cover: cover4, title: '账户冻结交解冻费', desc: '拆解刷单平台以账户冻结为由，要求继续缴纳解冻费和保证金的二次诈骗。', tags: ['#账户冻结', '#解冻费'], collected: false },
  { id: 5, cover: cover5, title: '宝妈在家兼职刷单', desc: '针对宝妈群体包装在家带娃也能赚钱的兼职广告，实为刷单返利骗局。', tags: ['#宝妈兼职', '#在家赚钱'], collected: false },
  { id: 6, cover: cover6, title: '大学生赚学杂费刷单', desc: '揭露瞄准大学生赚零花和学杂费需求的刷单诈骗，防止陷入垫资陷阱。', tags: ['#大学生兼职', '#学杂费'], collected: false },
  { id: 7, cover: cover7, title: '兼职先交保证金？日结高薪是套路', desc: '警惕任何声称日结高薪却要求先交保证金、培训费的兼职信息，基本都是骗局。', tags: ['#保证金', '#日结高薪'], collected: false }
])
</script>

<style lang="scss" scoped>
</style>
