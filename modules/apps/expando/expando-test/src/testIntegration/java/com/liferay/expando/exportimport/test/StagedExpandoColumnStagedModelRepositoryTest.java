/**
 * SPDX-FileCopyrightText: (c) 2000 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.expando.exportimport.test;

import com.liferay.arquillian.extension.junit.bridge.junit.Arquillian;
import com.liferay.expando.kernel.model.ExpandoColumn;
import com.liferay.expando.kernel.model.ExpandoColumnConstants;
import com.liferay.expando.kernel.model.ExpandoTable;
import com.liferay.expando.kernel.model.adapter.StagedExpandoColumn;
import com.liferay.expando.kernel.service.ExpandoColumnLocalService;
import com.liferay.expando.test.util.ExpandoTestUtil;
import com.liferay.exportimport.kernel.lar.PortletDataContextFactoryUtil;
import com.liferay.exportimport.staged.model.repository.StagedModelRepository;
import com.liferay.exportimport.staged.model.repository.StagedModelRepositoryRegistryUtil;
import com.liferay.portal.kernel.dao.orm.ActionableDynamicQuery;
import com.liferay.portal.kernel.model.User;
import com.liferay.portal.kernel.test.rule.AggregateTestRule;
import com.liferay.portal.kernel.test.rule.DeleteAfterTestRun;
import com.liferay.portal.kernel.test.util.RandomTestUtil;
import com.liferay.portal.kernel.test.util.TestPropsValues;
import com.liferay.portal.kernel.util.PortalUtil;
import com.liferay.portal.model.adapter.util.ModelAdapterUtil;
import com.liferay.portal.test.rule.Inject;
import com.liferay.portal.test.rule.LiferayIntegrationTestRule;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import org.junit.Assert;
import org.junit.Before;
import org.junit.ClassRule;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;

/**
 * @author Balázs Sáfrány-Kovalik
 */
@RunWith(Arquillian.class)
public class StagedExpandoColumnStagedModelRepositoryTest {

	@ClassRule
	@Rule
	public static final AggregateTestRule aggregateTestRule =
		new LiferayIntegrationTestRule();

	@Before
	public void setUp() throws Exception {
		_expandoTable = ExpandoTestUtil.addTable(
			PortalUtil.getClassNameId(User.class), "CUSTOM_FIELDS");

		_stagedModelRepository =
			(StagedModelRepository<StagedExpandoColumn>)
				StagedModelRepositoryRegistryUtil.getStagedModelRepository(
					StagedExpandoColumn.class.getName());
	}

	@Test
	public void testExportImportKeepsCheckboxValues() throws Exception {
		ExpandoColumn originalExpandoColumn =
			_expandoColumnLocalService.addColumn(
				_expandoTable.getTableId(), RandomTestUtil.randomString(),
				ExpandoColumnConstants.STRING, RandomTestUtil.randomString());

		StagedExpandoColumn stagedExpandoColumn = ModelAdapterUtil.adapt(
			originalExpandoColumn, ExpandoColumn.class,
			StagedExpandoColumn.class);

		_expandoColumnLocalService.deleteColumn(
			originalExpandoColumn.getColumnId());

		StagedExpandoColumn importedStagedExpandoColumn =
			_stagedModelRepository.addStagedModel(null, stagedExpandoColumn);

		ExpandoColumn importedExpandoColumn =
			_expandoColumnLocalService.getExpandoColumn(
				importedStagedExpandoColumn.getColumnId());

		Assert.assertEquals(
			originalExpandoColumn.getDefaultData(),
			importedExpandoColumn.getDefaultData());
	}

	@Test
	public void testGetExportActionableDynamicQuery() throws Exception {
		for (int i = 0; i < 3; i++) {
			_expandoColumnLocalService.addColumn(
				_expandoTable.getTableId(), RandomTestUtil.randomString(),
				ExpandoColumnConstants.STRING);
		}

		ActionableDynamicQuery actionableDynamicQuery =
			_stagedModelRepository.getExportActionableDynamicQuery(
				PortletDataContextFactoryUtil.createExportPortletDataContext(
					TestPropsValues.getCompanyId(),
					TestPropsValues.getGroupId(), new HashMap<>(), null, null,
					null));

		actionableDynamicQuery.setInterval(1);

		List<ExpandoColumn> expandoColumns = new ArrayList<>();

		actionableDynamicQuery.setPerformActionMethod(
			(ExpandoColumn expandoColumn) -> {
				if (expandoColumn.getTableId() == _expandoTable.getTableId()) {
					expandoColumns.add(expandoColumn);
				}
			});

		actionableDynamicQuery.performActions();

		Assert.assertEquals(
			expandoColumns.toString(), 3, expandoColumns.size());
	}

	@Inject
	private ExpandoColumnLocalService _expandoColumnLocalService;

	@DeleteAfterTestRun
	private ExpandoTable _expandoTable;

	private StagedModelRepository<StagedExpandoColumn> _stagedModelRepository;

}