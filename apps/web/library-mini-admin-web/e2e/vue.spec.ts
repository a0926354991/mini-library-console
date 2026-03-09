import { expect, test } from '@playwright/test'

test('smoke: create book -> checkout -> return', async ({ page }) => {
  await page.goto('/')

  await page.getByTestId('input-title').fill('Clean Code')
  await page.getByTestId('input-author').fill('Robert C. Martin')
  await page.getByTestId('input-total-quantity').fill('1')
  await page.getByTestId('submit-add-book').click()

  await expect(page.getByTestId('notification-message')).toContainText('書籍新增成功')
  await expect(page.getByTestId('books-table').getByText('Clean Code').first()).toBeVisible()

  const borrowerInput = page.locator('[data-testid^="borrower-input-"]').first()
  await borrowerInput.fill('Samson')
  const borrowButton = page.locator('[data-testid^="borrow-button-"]').first()
  await borrowButton.click()

  await expect(page.getByTestId('notification-message')).toContainText('借出成功')
  await expect(page.locator('[data-testid^="book-status-"]').first()).toContainText('已借出')
  await expect(page.locator('[data-testid^="loan-status-"]').first()).toContainText('借閱中')

  const returnButton = page.locator('[data-testid^="return-button-"]').first()
  await returnButton.click()

  await expect(page.getByTestId('notification-message')).toContainText('歸還成功')
  await expect(page.locator('[data-testid^="loan-status-"]').first()).toContainText('已歸還')
})
