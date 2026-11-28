<template>
  <div class="py-2">
    <div class="mb-6">
      <h2 class="text-2xl font-bold text-on-surface tracking-tight mb-1">贷款征信类</h2>
      <p class="text-sm text-on-surface-variant">警惕虚假贷款、征信修复等金融诈骗套路</p>
    </div>
    <CourseGrid :courses="courses" />
  </div>
</template>

<script setup>
import { reactive } from 'vue'
import CourseGrid from '@/components/CourseGrid.vue'
import cover1 from '@/assets/personal_learning_covers/LoanPage/1.jpg'
import cover2 from '@/assets/personal_learning_covers/LoanPage/2.jpg'
import cover3 from '@/assets/personal_learning_covers/LoanPage/3.webp'
import cover4 from '@/assets/personal_learning_covers/LoanPage/4.webp'
import cover5 from '@/assets/personal_learning_covers/LoanPage/5.webp'
import cover6 from '@/assets/personal_learning_covers/LoanPage/6.jpeg'

const courses = reactive([
  { id: 1, cover: cover1, title: '贷款免押金？先交钱是坑', desc: '揭露以"无抵押、免押金"为噱头，诱导先缴纳保证金再消失的虚假贷款套路。', tags: ['#免押金骗局', '#预付费陷阱'], collected: false },
  { id: 2, cover: cover2, title: '账户冻结解冻费骗局', desc: '拆解以账户异常被冻结为由，要求缴纳解冻费才能提款的诈骗手法。', tags: ['#账户冻结', '#解冻费骗局'], collected: false },
  { id: 3, cover: cover3, title: '花钱洗白征信？别上当', desc: '揭露所谓"征信修复"公司收费包装的违法服务真相，征信污点无法人为删除。', tags: ['#征信修复', '#违法中介'], collected: false },
  { id: 4, cover: cover4, title: '注销校园贷客服来电', desc: '识破假冒贷款平台客服来电，以注销账户影响征信为由实施诈骗的常见话术。', tags: ['#校园贷注销', '#虚假客服'], collected: false },
  { id: 5, cover: cover5, title: '预付利息低息贷款', desc: '拆解先预缴数期利息才能下款的所谓低息贷款，揭示其资金骗局真相。', tags: ['#低息诈骗', '#预付利息'], collected: false },
  { id: 6, cover: cover6, title: '求职诈骗：高薪兼职、先交费？全是套路', desc: '揭露以招聘高薪兼职为诱饵，要求先缴纳培训费、保证金的求职诈骗全流程。', tags: ['#求职陷阱', '#培训贷'], collected: false }
])
</script>

<style lang="scss" scoped>
</style>
