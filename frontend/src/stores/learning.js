import { computed, ref } from 'vue'
import { defineStore } from 'pinia'
import { useUserStore } from './user'

export const useLearningStore = defineStore('lingzhi-learning', () => {
  const userStore = useUserStore()
  const users = ref({})
  const records = computed(() => users.value[userStore.userInfo.id] || {})
  const bookmarks = computed(() => Object.values(records.value).filter(item => item.bookmarked))
  const completed = computed(() => Object.values(records.value)
    .filter(item => item.completedAt)
    .sort((a, b) => b.completedAt.localeCompare(a.completedAt)))

  const save = (course, route, changes) => {
    const userId = userStore.userInfo.id
    if (!userId) return
    const key = `${route}:${course.id}`
    users.value[userId] ??= {}
    users.value[userId][key] = {
      id: course.id,
      route,
      title: course.title,
      ...records.value[key],
      ...changes
    }
  }

  const isBookmarked = (course, route) => Boolean(records.value[`${route}:${course.id}`]?.bookmarked)
  const toggleBookmark = (course, route) => save(course, route, { bookmarked: !isBookmarked(course, route) })
  const markComplete = (course, route) => save(course, route, { completedAt: new Date().toISOString() })

  return { users, bookmarks, completed, isBookmarked, toggleBookmark, markComplete }
}, { persist: true })
