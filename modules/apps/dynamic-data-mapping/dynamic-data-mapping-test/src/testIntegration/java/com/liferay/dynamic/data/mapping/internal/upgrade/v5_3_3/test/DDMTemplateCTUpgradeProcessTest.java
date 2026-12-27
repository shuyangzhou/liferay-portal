/**
 * SPDX-FileCopyrightText: (c) 2024 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.dynamic.data.mapping.internal.upgrade.v5_3_3.test;

import com.liferay.dynamic.data.mapping.model.DDMTemplate;
import com.liferay.dynamic.data.mapping.service.DDMTemplateLocalService;
import com.liferay.petra.lang.SafeCloseable;
import com.liferay.portal.kernel.cache.MultiVMPool;
import com.liferay.portal.kernel.change.tracking.CTCollectionThreadLocal;
import com.liferay.portal.kernel.model.change.tracking.CTModel;
import com.liferay.portal.test.rule.Inject;

import org.junit.Assert;

/**
 * @author Pedro Leite
 */
public class DDMTemplateCTUpgradeProcessTest
	extends com.liferay.dynamic.data.mapping.upgrade.v4_3_2.test.
				DDMTemplateCTUpgradeProcessTest {

	@Override
	protected String getUpgradeStepClassName() {
		return "com.liferay.dynamic.data.mapping.internal.upgrade.v5_3_3." +
			"BrowserSnifferDDMTemplateTemplateUpgradeProcess";
	}

	@Override
	protected void runUpgrade() throws Exception {
		super.runUpgrade();

		_multiVMPool.clear();

		try (SafeCloseable safeCloseable =
				CTCollectionThreadLocal.setCTCollectionIdWithSafeCloseable(
					_ddmTemplate.getCtCollectionId())) {

			DDMTemplate ddmTemplate = _ddmTemplateLocalService.getDDMTemplate(
				_ddmTemplate.getTemplateId());

			Assert.assertEquals(
				"${browserSniffer.isMobile(request)}", ddmTemplate.getScript());
		}
	}

	@Override
	protected CTModel<?> updateCTModel(CTModel<?> ctModel) throws Exception {
		DDMTemplate ddmTemplate = (DDMTemplate)ctModel;

		ddmTemplate.setScript(
			"<#assign browserSnifferUtil = serviceLocator.findService(" +
				"\"com.liferay.portal.kernel.servlet.BrowserSnifferUtil\") " +
					"/>${browserSnifferUtil.isMobile(request)}");

		_ddmTemplate = _ddmTemplateLocalService.updateDDMTemplate(ddmTemplate);

		return _ddmTemplate;
	}

	private DDMTemplate _ddmTemplate;

	@Inject
	private DDMTemplateLocalService _ddmTemplateLocalService;

	@Inject
	private MultiVMPool _multiVMPool;

}