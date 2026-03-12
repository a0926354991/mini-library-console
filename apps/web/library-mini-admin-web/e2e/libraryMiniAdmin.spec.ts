import { expect, test } from '@playwright/test'

test('create, borrow, and return a book', async ({ page, browserName }) => {
  const title = `Clean Code ${browserName}`

  await page.goto('/')

  await page.getByTestId('add-book-title-input').fill(title)
  await page.getByTestId('add-book-author-input').fill('Robert C. Martin')
  await page.getByTestId('add-book-copies-input').fill('3')
  await page.getByTestId('add-book-submit-button').click()

  await expect(page.getByTestId('add-book-feedback')).toContainText('書籍已加入館藏')
  await expect(page.getByTestId('book-table')).toContainText(title)

  await page.getByTestId('borrow-book-select').selectOption({ label: `${title} / 可借 3` })
  await page.getByTestId('borrower-name-input').fill('Samson')
  await page.getByTestId('borrow-submit-button').click()

  await expect(page.getByTestId('borrow-feedback')).toContainText('Samson')
  await expect(page.getByTestId('book-table')).toContainText('2 / 3')
  await expect(page.getByTestId('book-table')).toContainText('已借出')
  await expect(page.getByTestId('book-table')).toContainText('Samson')

  const returnButton = page.getByTestId(/^return-button-BOOK-/)
  await returnButton.click()

  await expect(page.getByTestId('return-feedback')).toContainText('已完成歸還')
  await expect(page.getByTestId('book-table')).toContainText('3 / 3')
  await expect(page.getByTestId('book-table')).toContainText('可借')
  await expect(page.getByTestId('book-table')).toContainText('待借出')
})
