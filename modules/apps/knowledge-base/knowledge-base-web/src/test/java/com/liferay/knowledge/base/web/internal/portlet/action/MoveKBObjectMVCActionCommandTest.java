/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.knowledge.base.web.internal.portlet.action;

import com.liferay.knowledge.base.model.KBArticle;
import com.liferay.knowledge.base.service.KBArticleService;
import com.liferay.knowledge.base.service.KBFolderService;
import com.liferay.portal.kernel.test.ReflectionTestUtil;
import com.liferay.portal.kernel.test.util.RandomTestUtil;
import com.liferay.portal.kernel.util.ListUtil;
import com.liferay.portal.kernel.util.OrderByComparator;
import com.liferay.portal.test.rule.LiferayUnitTestRule;

import java.util.Arrays;
import java.util.List;

import org.junit.Assert;
import org.junit.Before;
import org.junit.ClassRule;
import org.junit.Rule;
import org.junit.Test;

import org.mockito.Mockito;

/**
 * @author Shuyang Zhou
 */
public class MoveKBObjectMVCActionCommandTest {

	@ClassRule
	@Rule
	public static final LiferayUnitTestRule liferayUnitTestRule =
		LiferayUnitTestRule.INSTANCE;

	@Before
	public void setUp() {
		List<KBArticle> kbArticles = Arrays.asList(
			_getKBArticle(1), _getKBArticle(2), _getKBArticle(3));

		Mockito.when(
			_kbArticleService.getKBArticles(
				Mockito.anyLong(), Mockito.anyLong(), Mockito.anyInt(),
				Mockito.anyInt(), Mockito.anyInt(), Mockito.any())
		).thenAnswer(
			invocationOnMock -> ListUtil.subList(
				ListUtil.sort(
					kbArticles,
					(OrderByComparator<KBArticle>)invocationOnMock.getArgument(
						5)),
				invocationOnMock.getArgument(3),
				invocationOnMock.getArgument(4))
		);

		ReflectionTestUtil.setFieldValue(
			_moveKBObjectMVCActionCommand, "_kbArticleService",
			_kbArticleService);

		ReflectionTestUtil.setFieldValue(
			_moveKBObjectMVCActionCommand, "_kbFolderService",
			_kbFolderService);
	}

	@Test
	public void testGetPriority() throws Exception {
		_testGetPriority(0.5, 2, 1);
		_testGetPriority(0.5, 2, 2);
		_testGetPriority(1.5, 2, 3);
		_testGetPriority(4, 0, -1);
		_testGetPriority(4, 2, -1);
		_testGetPriority(4, 2, 5);
	}

	private KBArticle _getKBArticle(double priority) {
		KBArticle kbArticle = Mockito.mock(KBArticle.class);

		Mockito.when(
			kbArticle.getPriority()
		).thenReturn(
			priority
		);

		return kbArticle;
	}

	private void _testGetPriority(
			double expectedPriority, int kbFoldersCount, int position)
		throws Exception {

		Mockito.when(
			_kbFolderService.getKBFoldersCount(
				Mockito.anyLong(), Mockito.anyLong())
		).thenReturn(
			kbFoldersCount
		);

		Assert.assertEquals(
			expectedPriority,
			ReflectionTestUtil.<Double>invoke(
				_moveKBObjectMVCActionCommand, "_getPriority",
				new Class<?>[] {KBArticle.class, long.class, int.class},
				_getKBArticle(RandomTestUtil.randomInt()),
				RandomTestUtil.randomLong(), position),
			0);
	}

	private final KBArticleService _kbArticleService = Mockito.mock(
		KBArticleService.class);
	private final KBFolderService _kbFolderService = Mockito.mock(
		KBFolderService.class);
	private final MoveKBObjectMVCActionCommand _moveKBObjectMVCActionCommand =
		new MoveKBObjectMVCActionCommand();

}