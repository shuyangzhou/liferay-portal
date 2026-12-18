/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.portal.spring.aop;

import com.liferay.petra.string.StringBundler;
import com.liferay.portal.kernel.aop.ModelLookup;
import com.liferay.portal.kernel.exception.NoSuchModelException;
import com.liferay.portal.kernel.model.Company;
import com.liferay.portal.kernel.model.Group;
import com.liferay.portal.kernel.model.PersistedModel;
import com.liferay.portal.kernel.model.ShardedModel;
import com.liferay.portal.kernel.module.util.SystemBundleUtil;
import com.liferay.portal.kernel.security.auth.PrincipalException;
import com.liferay.portal.kernel.security.permission.PermissionChecker;
import com.liferay.portal.kernel.security.permission.PermissionThreadLocal;
import com.liferay.portal.kernel.service.PersistedModelLocalService;
import com.liferay.portal.kernel.test.util.RandomTestUtil;
import com.liferay.portal.kernel.util.MapUtil;
import com.liferay.portal.kernel.util.ProxyUtil;
import com.liferay.portal.security.permission.SimplePermissionChecker;
import com.liferay.portal.test.rule.LiferayUnitTestRule;

import java.io.Serializable;

import java.util.HashMap;
import java.util.Map;

import org.junit.After;
import org.junit.Assert;
import org.junit.Before;
import org.junit.ClassRule;
import org.junit.Rule;
import org.junit.Test;

import org.osgi.framework.BundleContext;
import org.osgi.framework.ServiceRegistration;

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

		BundleContext bundleContext = SystemBundleUtil.getBundleContext();

		_serviceRegistration = bundleContext.registerService(
			PersistedModelLocalService.class,
			new PersistedModelLocalService() {

				@Override
				public PersistedModel deletePersistedModel(
					PersistedModel persistedModel) {

					throw new UnsupportedOperationException();
				}

				@Override
				public PersistedModel fetchPersistedModel(
					Serializable primaryKeyObj) {

					return _persistedModels.get(primaryKeyObj);
				}

				@Override
				public PersistedModel getPersistedModel(
						Serializable primaryKeyObj)
					throws NoSuchModelException {

					PersistedModel persistedModel = _persistedModels.get(
						primaryKeyObj);

					if (persistedModel == null) {
						throw new NoSuchModelException();
					}

					return persistedModel;
				}

			},
			MapUtil.singletonDictionary(
				"model.class.name", TestModel.class.getName()));
	}

	@After
	public void tearDown() {
		PermissionThreadLocal.setPermissionChecker(_permissionChecker);

		_serviceRegistration.unregister();
	}

	@Test
	public void testValidate() throws Exception {
		_testValidate(ModelLookup.FETCH);
		_testValidate(ModelLookup.GET);
	}

	@Test
	public void testValidateCompany() throws Exception {
		InCompanyArgumentValidator inCompanyArgumentValidator =
			new InCompanyArgumentValidator(
				0, Company.class, false, ModelLookup.GET);

		inCompanyArgumentValidator.validate(new Object[] {_COMPANY_ID});

		Assert.assertThrows(
			PrincipalException.class,
			() -> inCompanyArgumentValidator.validate(new Object[] {-1L}));
		Assert.assertThrows(
			PrincipalException.class,
			() -> inCompanyArgumentValidator.validate(new Object[] {0L}));

		PrincipalException principalException = Assert.assertThrows(
			PrincipalException.class,
			() -> inCompanyArgumentValidator.validate(
				new Object[] {_COMPANY_ID + 1}));

		Assert.assertEquals(
			StringBundler.concat(
				"Company ", _COMPANY_ID + 1, " is not the current company ",
				_COMPANY_ID),
			principalException.getMessage());
	}

	@Test
	public void testValidateFetch() throws Exception {
		InCompanyArgumentValidator inCompanyArgumentValidator =
			new InCompanyArgumentValidator(
				0, TestModel.class, false, ModelLookup.FETCH);

		inCompanyArgumentValidator.validate(
			new Object[] {RandomTestUtil.randomLong()});
	}

	@Test
	public void testValidateGet() throws Exception {
		InCompanyArgumentValidator inCompanyArgumentValidator =
			new InCompanyArgumentValidator(
				0, TestModel.class, false, ModelLookup.GET);

		Assert.assertThrows(
			NoSuchModelException.class,
			() -> inCompanyArgumentValidator.validate(
				new Object[] {RandomTestUtil.randomLong()}));
	}

	@Test
	public void testValidateZeroOrLess() throws Exception {
		InCompanyArgumentValidator inCompanyArgumentValidator =
			new InCompanyArgumentValidator(
				0, Group.class, false, ModelLookup.GET);

		inCompanyArgumentValidator.validate(new Object[] {-1L});
		inCompanyArgumentValidator.validate(new Object[] {0L});
	}

	private long _addTestModel(long companyId) {
		long primaryKey = RandomTestUtil.randomLong();

		_persistedModels.put(
			primaryKey,
			(PersistedModel)ProxyUtil.newProxyInstance(
				InCompanyArgumentValidatorTest.class.getClassLoader(),
				new Class<?>[] {PersistedModel.class, ShardedModel.class},
				(proxy, method, arguments) -> {
					String methodName = method.getName();

					if (methodName.equals("getCompanyId")) {
						return companyId;
					}

					throw new UnsupportedOperationException(methodName);
				}));

		return primaryKey;
	}

	private void _testValidate(ModelLookup modelLookup) throws Exception {
		InCompanyArgumentValidator inCompanyArgumentValidator =
			new InCompanyArgumentValidator(
				1, TestModel.class, false, modelLookup);
		long otherCompanyPrimaryKey = _addTestModel(_COMPANY_ID + 1);
		long primaryKey = _addTestModel(_COMPANY_ID);

		inCompanyArgumentValidator.validate(new Object[] {null, primaryKey});

		NoSuchModelException noSuchModelException = Assert.assertThrows(
			NoSuchModelException.class,
			() -> inCompanyArgumentValidator.validate(
				new Object[] {null, otherCompanyPrimaryKey}));

		Assert.assertEquals(
			StringBundler.concat(
				"No ", TestModel.class.getName(), " exists with the primary ",
				"key ", otherCompanyPrimaryKey, " in company ", _COMPANY_ID),
			noSuchModelException.getMessage());
	}

	private static final long _COMPANY_ID = RandomTestUtil.randomLong();

	private PermissionChecker _permissionChecker;
	private final Map<Serializable, PersistedModel> _persistedModels =
		new HashMap<>();
	private ServiceRegistration<?> _serviceRegistration;

	private interface TestModel {
	}

}