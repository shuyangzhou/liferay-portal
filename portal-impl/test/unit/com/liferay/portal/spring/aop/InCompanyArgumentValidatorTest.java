/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.portal.spring.aop;

import com.liferay.portal.kernel.aop.InCompany;
import com.liferay.portal.kernel.model.Group;
import com.liferay.portal.kernel.security.auth.PrincipalException;
import com.liferay.portal.kernel.security.permission.PermissionChecker;
import com.liferay.portal.kernel.security.permission.PermissionThreadLocal;
import com.liferay.portal.kernel.test.util.RandomTestUtil;
import com.liferay.portal.security.permission.SimplePermissionChecker;
import com.liferay.portal.test.rule.LiferayUnitTestRule;

import java.lang.annotation.Annotation;
import java.lang.reflect.Method;

import org.junit.After;
import org.junit.Assert;
import org.junit.Before;
import org.junit.ClassRule;
import org.junit.Rule;
import org.junit.Test;

/**
 * @author Shuyang Zhou
 */
public class InCompanyArgumentValidatorTest {

	@ClassRule
	@Rule
	public static final LiferayUnitTestRule liferayUnitTestRule =
		LiferayUnitTestRule.INSTANCE;

	@Before
	public void setUp() throws Exception {
		_permissionChecker = PermissionThreadLocal.getPermissionChecker();

		PermissionThreadLocal.setPermissionChecker(
			new SimplePermissionChecker() {

				@Override
				public long getCompanyId() {
					return _COMPANY_ID;
				}

			});

		Method method = TestService.class.getMethod(
			"test", long.class, long.class);

		Annotation[][] parameterAnnotations = method.getParameterAnnotations();

		_companyInCompany = (InCompany)parameterAnnotations[0][0];
		_groupInCompany = (InCompany)parameterAnnotations[1][0];
	}

	@After
	public void tearDown() {
		PermissionThreadLocal.setPermissionChecker(_permissionChecker);
	}

	@Test
	public void testValidateCompany() throws Exception {
		_inCompanyArgumentValidator.validate(
			_companyInCompany, _COMPANY_ID, null);

		Assert.assertThrows(
			PrincipalException.class,
			() -> _inCompanyArgumentValidator.validate(
				_companyInCompany, -1L, null));
		Assert.assertThrows(
			PrincipalException.class,
			() -> _inCompanyArgumentValidator.validate(
				_companyInCompany, 0L, null));
		Assert.assertThrows(
			PrincipalException.class,
			() -> _inCompanyArgumentValidator.validate(
				_companyInCompany, _COMPANY_ID + 1, null));
	}

	@Test
	public void testValidateZeroOrLess() throws Exception {
		_inCompanyArgumentValidator.validate(_groupInCompany, -1L, null);
		_inCompanyArgumentValidator.validate(_groupInCompany, 0L, null);
	}

	private static final long _COMPANY_ID = RandomTestUtil.randomLong();

	private InCompany _companyInCompany;
	private InCompany _groupInCompany;
	private final InCompanyArgumentValidator _inCompanyArgumentValidator =
		new InCompanyArgumentValidator();
	private PermissionChecker _permissionChecker;

	private interface TestService {

		public void test(
			@InCompany long companyId,
			@InCompany(model = Group.class) long groupId);

	}

}