<template>
  <div class="py-2">
    <div class="mb-6">
      <h2 class="text-2xl font-bold text-on-surface tracking-tight mb-1">情感社交类</h2>
      <p class="text-sm text-on-surface-variant">防范利用情感关系实施的网络诈骗行为</p>
    </div>
    <CourseGrid :courses="courses" />
  </div>
</template>

<script setup>
import { reactive } from 'vue'
import CourseGrid from '@/components/CourseGrid.vue'
import cover1 from '@/assets/personal_learning_covers/SocialPage/1.jpg'
import cover2 from '@/assets/personal_learning_covers/SocialPage/2.jpg'
import cover3 from '@/assets/personal_learning_covers/SocialPage/3.jpg'
import cover4 from '@/assets/personal_learning_covers/SocialPage/4.webp'
import cover5 from '@/assets/personal_learning_covers/SocialPage/5.jpg'
import cover6 from '@/assets/personal_learning_covers/SocialPage/6.jpg'
import cover7 from '@/assets/personal_learning_covers/SocialPage/7.webp'

const courses = reactive([
  { id: 1, cover: cover1, title: '网恋带你投资博彩', desc: '识别网恋对象以感情铺垫后，带你参与博彩或虚假投资平台的典型套路。', tags: ['#网恋诈骗', '#博彩投资'], collected: false },
  { id: 2, cover: cover2, title: '裸聊敲诈安装APP', desc: '揭露以裸聊为诱饵，诱导安装木马APP后录屏敲诈勒索的高发骗局。', tags: ['#裸聊敲诈', '#木马APP'], collected: false },
  { id: 3, cover: cover3, title: '网恋装穷卖惨借钱', desc: '警惕网恋对象通过编造生病、欠债、家庭困难等理由持续借钱。', tags: ['#卖惨借钱', '#情感操控'], collected: false },
  { id: 4, cover: cover4, title: '打错电话加好友谈钱', desc: '分析从打错电话、加错微信开始建立关系，最终转入借钱或投资话题的诈骗流程。', tags: ['#陌生搭讪', '#关系铺垫'], collected: false },
  { id: 5, cover: cover5, title: '游戏CP骗皮肤账号', desc: '识别游戏社交中的CP关系骗局，防止账号、皮肤或礼物被骗走。', tags: ['#游戏社交', '#账号诈骗'], collected: false },
  { id: 6, cover: cover6, title: '婚恋平台没见面就谈彩礼', desc: '警惕婚恋平台中未见面便以订婚、彩礼、路费等名义索要钱财的行为。', tags: ['#婚恋平台', '#彩礼诈骗'], collected: false },
  { id: 7, cover: cover7, title: '交友软件杀猪盘？网恋带你投资是陷阱', desc: '系统讲解交友软件杀猪盘的养号、养感情、诱导投资到收割的全过程。', tags: ['#杀猪盘', '#交友软件'], collected: false }
])
</script>

<style lang="scss" scoped>
</style>
