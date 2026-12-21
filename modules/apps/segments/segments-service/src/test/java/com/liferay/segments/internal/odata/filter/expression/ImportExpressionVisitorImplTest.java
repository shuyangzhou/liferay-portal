/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.segments.internal.odata.filter.expression;

import com.liferay.exportimport.kernel.lar.PortletDataContext;
import com.liferay.portal.kernel.model.Role;
import com.liferay.portal.kernel.util.HashMapBuilder;
import com.liferay.portal.kernel.util.ProxyUtil;
import com.liferay.portal.odata.entity.EntityField;
import com.liferay.portal.odata.entity.EntityModel;
import com.liferay.portal.odata.entity.IdEntityField;
import com.liferay.portal.odata.filter.expression.BinaryExpression;
import com.liferay.portal.test.rule.LiferayUnitTestRule;
import com.liferay.segments.field.customizer.SegmentsFieldCustomizer;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import org.junit.Assert;
import org.junit.ClassRule;
import org.junit.Rule;
import org.junit.Test;

/**
 * @author Shuyang Zhou
 */
public class ImportExpressionVisitorImplTest {

	@ClassRule
	@Rule
	public static final LiferayUnitTestRule liferayUnitTestRule =
		LiferayUnitTestRule.INSTANCE;

	@Test
	public void testVisitBinaryExpressionOperation() {
		EntityField groupIdsEntityField = new IdEntityField(
			"groupIds", locale -> "groupIds", String::valueOf);
		EntityField roleIdsEntityField = new IdEntityField(
			"roleIds", locale -> "roleIds", String::valueOf);

		ImportExpressionVisitorImpl importExpressionVisitorImpl =
			new ImportExpressionVisitorImpl(
				(PortletDataContext)ProxyUtil.newProxyInstance(
					PortletDataContext.class.getClassLoader(),
					new Class<?>[] {PortletDataContext.class},
					(proxy, method, args) -> {
						if (Objects.equals(
								method.getName(), "getNewPrimaryKeysMap") &&
							Objects.equals(args[0], Role.class.getName())) {

							return Collections.singletonMap(123L, 456L);
						}

						throw new UnsupportedOperationException();
					}),
				new EntityModel() {

					@Override
					public Map<String, EntityField> getEntityFieldsMap() {
						return HashMapBuilder.put(
							"groupIds", groupIdsEntityField
						).put(
							"roleIds", roleIdsEntityField
						).build();
					}

				},
				"(groupIds eq '12345') and (roleIds eq '123')",
				(entityName, fieldName) -> {
					if (!fieldName.equals("roleIds")) {
						return null;
					}

					return new SegmentsFieldCustomizer() {

						@Override
						public String getClassName() {
							return Role.class.getName();
						}

						@Override
						public List<String> getFieldNames() {
							return null;
						}

						@Override
						public String getKey() {
							return null;
						}

					};
				});

		importExpressionVisitorImpl.visitBinaryExpressionOperation(
			BinaryExpression.Operation.EQ, groupIdsEntityField, "12345");

		Assert.assertEquals(
			"(groupIds eq '12345') and (roleIds eq '456')",
			importExpressionVisitorImpl.visitBinaryExpressionOperation(
				BinaryExpression.Operation.EQ, roleIdsEntityField, "123"));
	}

}