/**
 * SPDX-FileCopyrightText: (c) 2000 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.knowledge.base.web.internal.exportimport.data.handler.test;

import com.liferay.arquillian.extension.junit.bridge.junit.Arquillian;
import com.liferay.exportimport.kernel.lar.DataLevel;
import com.liferay.exportimport.portlet.preferences.processor.ExportImportPortletPreferencesProcessor;
import com.liferay.exportimport.test.util.lar.BasePortletDataHandlerTestCase;
import com.liferay.knowledge.base.constants.KBFolderConstants;
import com.liferay.knowledge.base.constants.KBPortletKeys;
import com.liferay.knowledge.base.model.KBArticle;
import com.liferay.knowledge.base.model.KBFolder;
import com.liferay.knowledge.base.service.KBArticleLocalServiceUtil;
import com.liferay.knowledge.base.service.KBFolderLocalServiceUtil;
import com.liferay.petra.function.transform.TransformUtil;
import com.liferay.portal.kernel.test.rule.AggregateTestRule;
import com.liferay.portal.kernel.test.util.RandomTestUtil;
import com.liferay.portal.kernel.test.util.ServiceContextTestUtil;
import com.liferay.portal.kernel.test.util.TestPropsValues;
import com.liferay.portal.kernel.util.PortalUtil;
import com.liferay.portal.kernel.xml.Element;
import com.liferay.portal.test.rule.Inject;
import com.liferay.portal.test.rule.LiferayIntegrationTestRule;
import com.liferay.portlet.PortletPreferencesImpl;

import jakarta.portlet.PortletPreferences;

import java.util.Arrays;
import java.util.Date;

import org.junit.Assert;
import org.junit.ClassRule;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;

/**
 * @author Zoltan Csaszi
 * @author Gergely Mathe
 */
@RunWith(Arquillian.class)
public class KBDisplayPortletDataHandlerTest
	extends BasePortletDataHandlerTestCase {

	@ClassRule
	@Rule
	public static final AggregateTestRule aggregateTestRule =
		new LiferayIntegrationTestRule();

	@Test
	public void testProcessExportPortletPreferences() throws Exception {
		KBFolder kbFolder = _addKBFolder(
			KBFolderConstants.DEFAULT_PARENT_FOLDER_ID);

		_addKBArticle(_addKBFolder(kbFolder.getKbFolderId()));
		_addKBArticle(kbFolder);

		initContext();

		PortletPreferences portletPreferences = new PortletPreferencesImpl();

		portletPreferences.setValue(
			"resourceClassNameId",
			String.valueOf(
				PortalUtil.getClassNameId(KBFolderConstants.getClassName())));
		portletPreferences.setValue(
			"resourcePrimKey", String.valueOf(kbFolder.getKbFolderId()));

		_exportImportPortletPreferencesProcessor.
			processExportPortletPreferences(
				portletDataContext, portletPreferences);

		Element referencesElement = rootElement.element("references");

		Assert.assertEquals(
			Arrays.asList(
				KBFolder.class.getName(), KBArticle.class.getName(),
				KBFolder.class.getName(), KBArticle.class.getName()),
			TransformUtil.transform(
				referencesElement.elements("reference"),
				referenceElement -> referenceElement.attributeValue(
					"class-name")));
	}

	@Override
	protected void addStagedModels() throws Exception {
	}

	@Override
	protected DataLevel getDataLevel() {
		return DataLevel.PORTLET_INSTANCE;
	}

	@Override
	protected String[] getDataPortletPreferences() {
		return new String[] {"resourceClassNameId", "resourcePrimKey"};
	}

	@Override
	protected String getPortletId() {
		return KBPortletKeys.KNOWLEDGE_BASE_DISPLAY;
	}

	@Override
	protected String getSchemaVersion() {
		return "4.0.0";
	}

	@Override
	protected boolean isDataPortalLevel() {
		return false;
	}

	@Override
	protected boolean isDataPortletInstanceLevel() {
		return true;
	}

	@Override
	protected boolean isDataSiteLevel() {
		return false;
	}

	private void _addKBArticle(KBFolder kbFolder) throws Exception {
		KBArticleLocalServiceUtil.addKBArticle(
			null, TestPropsValues.getUserId(),
			PortalUtil.getClassNameId(KBFolderConstants.getClassName()),
			kbFolder.getKbFolderId(), RandomTestUtil.randomString(),
			RandomTestUtil.randomString(), RandomTestUtil.randomString(),
			RandomTestUtil.randomString(), null, null, new Date(), null, null,
			null,
			ServiceContextTestUtil.getServiceContext(
				stagingGroup, TestPropsValues.getUserId()));
	}

	private KBFolder _addKBFolder(long parentResourcePrimKey) throws Exception {
		return KBFolderLocalServiceUtil.addKBFolder(
			null, TestPropsValues.getUserId(), stagingGroup.getGroupId(),
			PortalUtil.getClassNameId(KBFolderConstants.getClassName()),
			parentResourcePrimKey, RandomTestUtil.randomString(),
			RandomTestUtil.randomString(),
			ServiceContextTestUtil.getServiceContext(
				stagingGroup, TestPropsValues.getUserId()));
	}

	@Inject(
		filter = "jakarta.portlet.name=" + KBPortletKeys.KNOWLEDGE_BASE_DISPLAY
	)
	private ExportImportPortletPreferencesProcessor
		_exportImportPortletPreferencesProcessor;

}