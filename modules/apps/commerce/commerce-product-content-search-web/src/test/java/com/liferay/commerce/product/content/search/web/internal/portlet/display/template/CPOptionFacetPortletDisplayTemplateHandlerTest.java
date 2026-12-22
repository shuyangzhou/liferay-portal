/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.commerce.product.content.search.web.internal.portlet.display.template;

import com.liferay.portal.kernel.template.TemplateVariableDefinition;
import com.liferay.portal.kernel.template.TemplateVariableGroup;
import com.liferay.portal.kernel.test.util.RandomTestUtil;
import com.liferay.portal.kernel.util.HashMapBuilder;
import com.liferay.portal.kernel.util.LocaleUtil;
import com.liferay.portal.kernel.util.ProxyUtil;
import com.liferay.portal.kernel.util.SetUtil;
import com.liferay.portal.test.rule.LiferayUnitTestRule;
import com.liferay.portlet.display.template.PortletDisplayTemplate;
import com.liferay.portlet.display.template.util.PortletDisplayTemplateUtil;

import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import org.junit.Assert;
import org.junit.ClassRule;
import org.junit.Rule;
import org.junit.Test;

import org.mockito.MockedStatic;
import org.mockito.Mockito;

/**
 * @author Shuyang Zhou
 */
public class CPOptionFacetPortletDisplayTemplateHandlerTest {

	@ClassRule
	@Rule
	public static final LiferayUnitTestRule liferayUnitTestRule =
		LiferayUnitTestRule.INSTANCE;

	@Test
	public void testGetTemplateVariableGroupsTermAccessors() throws Exception {
		try (MockedStatic<PortletDisplayTemplateUtil>
				portletDisplayTemplateUtilMockedStatic = Mockito.mockStatic(
					PortletDisplayTemplateUtil.class)) {

			PortletDisplayTemplate portletDisplayTemplate =
				(PortletDisplayTemplate)ProxyUtil.newProxyInstance(
					PortletDisplayTemplate.class.getClassLoader(),
					new Class<?>[] {PortletDisplayTemplate.class},
					(proxy, method, args) -> HashMapBuilder.put(
						"fields", new TemplateVariableGroup("fields")
					).build());

			portletDisplayTemplateUtilMockedStatic.when(
				PortletDisplayTemplateUtil::getPortletDisplayTemplate
			).thenReturn(
				portletDisplayTemplate
			);

			CPOptionFacetPortletDisplayTemplateHandler
				cpOptionFacetPortletDisplayTemplateHandler =
					new CPOptionFacetPortletDisplayTemplateHandler() {

						@Override
						public String[] getRestrictedVariables(
							String language) {

							return new String[0];
						}

					};

			Map<String, TemplateVariableGroup> templateVariableGroups =
				cpOptionFacetPortletDisplayTemplateHandler.
					getTemplateVariableGroups(
						RandomTestUtil.randomLong(), null, LocaleUtil.US);

			TemplateVariableGroup templateVariableGroup =
				templateVariableGroups.get("fields");

			Set<String> accessors = new HashSet<>();

			for (TemplateVariableDefinition templateVariableDefinition :
					templateVariableGroup.getTemplateVariableDefinitions()) {

				if (templateVariableDefinition.isCollection()) {
					templateVariableDefinition =
						templateVariableDefinition.
							getItemTemplateVariableDefinition();
				}

				String accessor = templateVariableDefinition.getAccessor();

				if (accessor == null) {
					continue;
				}

				accessors.add(accessor);
			}

			Assert.assertEquals(
				SetUtil.fromArray("getFrequency()", "getTerm()"), accessors);
		}
	}

}