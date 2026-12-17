/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.portal.spring.aop;

import com.liferay.petra.string.StringBundler;
import com.liferay.portal.kernel.aop.ModelLookup;
import com.liferay.portal.kernel.exception.NoSuchModelException;
import com.liferay.portal.kernel.model.Group;
import com.liferay.portal.kernel.model.GroupedModel;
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
public class InGroupArgumentValidatorTest {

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
	public void testValidateFetch() throws Exception {
		InGroupArgumentValidator inGroupArgumentValidator =
			_createInGroupArgumentValidator(ModelLookup.FETCH);

		inGroupArgumentValidator.validate(
			new Object[] {
				RandomTestUtil.randomLong(), RandomTestUtil.randomLong()
			});
	}

	@Test
	public void testValidateFetchGroupScopeZeroOrLess() throws Exception {
		_testValidateFetchGroupScopeZeroOrLess(-1);
		_testValidateFetchGroupScopeZeroOrLess(0);
	}

	@Test
	public void testValidateGet() throws Exception {
		InGroupArgumentValidator inGroupArgumentValidator =
			_createInGroupArgumentValidator(ModelLookup.GET);

		Assert.assertThrows(
			NoSuchModelException.class,
			() -> inGroupArgumentValidator.validate(
				new Object[] {
					RandomTestUtil.randomLong(), RandomTestUtil.randomLong()
				}));
	}

	@Test
	public void testValidateGetGroupScopeZeroOrLess() throws Exception {
		_testValidateGetGroupScopeZeroOrLess(-1);
		_testValidateGetGroupScopeZeroOrLess(0);
	}

	@Test
	public void testValidateGroupScopeModel() throws Exception {
		long groupId = RandomTestUtil.randomLong();

		long groupScopePrimaryKey = _addTestModel(_COMPANY_ID, groupId);
		long primaryKey = _addTestModel(_COMPANY_ID, groupId);

		InGroupArgumentValidator inGroupArgumentValidator =
			new InGroupArgumentValidator(
				1, TestModel.class, ModelLookup.GET, 0, TestModel.class);

		inGroupArgumentValidator.validate(
			new Object[] {groupScopePrimaryKey, primaryKey});

		long otherGroupPrimaryKey = _addTestModel(_COMPANY_ID, groupId + 1);

		Assert.assertThrows(
			NoSuchModelException.class,
			() -> inGroupArgumentValidator.validate(
				new Object[] {groupScopePrimaryKey, otherGroupPrimaryKey}));
	}

	@Test
	public void testValidateZeroOrLess() throws Exception {
		_testValidateZeroOrLess(ModelLookup.FETCH);
		_testValidateZeroOrLess(ModelLookup.GET);
	}

	private long _addTestModel(long companyId, long groupId) {
		long primaryKey = RandomTestUtil.randomLong();

		_persistedModels.put(
			primaryKey,
			(PersistedModel)ProxyUtil.newProxyInstance(
				InGroupArgumentValidatorTest.class.getClassLoader(),
				new Class<?>[] {
					GroupedModel.class, PersistedModel.class, ShardedModel.class
				},
				(proxy, method, arguments) -> {
					String methodName = method.getName();

					if (methodName.equals("getCompanyId")) {
						return companyId;
					}

					if (methodName.equals("getGroupId")) {
						return groupId;
					}

					throw new UnsupportedOperationException(methodName);
				}));

		return primaryKey;
	}

	private InGroupArgumentValidator _createInGroupArgumentValidator(
		ModelLookup modelLookup) {

		return new InGroupArgumentValidator(
			1, TestModel.class, modelLookup, 0, Group.class);
	}

	private void _testValidate(ModelLookup modelLookup) throws Exception {
		InGroupArgumentValidator inGroupArgumentValidator =
			_createInGroupArgumentValidator(modelLookup);

		long groupId = RandomTestUtil.randomLong();

		long primaryKey = _addTestModel(_COMPANY_ID, groupId);

		inGroupArgumentValidator.validate(new Object[] {groupId, primaryKey});

		Assert.assertThrows(
			NoSuchModelException.class,
			() -> inGroupArgumentValidator.validate(
				new Object[] {groupId + 1, primaryKey}));
	}

	private void _testValidateFetchGroupScopeZeroOrLess(long groupId)
		throws Exception {

		InGroupArgumentValidator inGroupArgumentValidator =
			_createInGroupArgumentValidator(ModelLookup.FETCH);
		long otherCompanyPrimaryKey = _addTestModel(_COMPANY_ID + 1, 0);
		long primaryKey = _addTestModel(
			_COMPANY_ID, RandomTestUtil.randomLong());

		inGroupArgumentValidator.validate(new Object[] {groupId, primaryKey});

		PrincipalException principalException = Assert.assertThrows(
			PrincipalException.class,
			() -> inGroupArgumentValidator.validate(
				new Object[] {groupId, otherCompanyPrimaryKey}));

		Assert.assertEquals(
			StringBundler.concat(
				"No ", TestModel.class.getName(), " exists with the primary ",
				"key ", otherCompanyPrimaryKey, " in company ", _COMPANY_ID),
			principalException.getMessage());
	}

	private void _testValidateGetGroupScopeZeroOrLess(long groupId)
		throws Exception {

		InGroupArgumentValidator inGroupArgumentValidator =
			_createInGroupArgumentValidator(ModelLookup.GET);
		long primaryKey = _addTestModel(
			_COMPANY_ID, RandomTestUtil.randomLong());

		Assert.assertThrows(
			NoSuchModelException.class,
			() -> inGroupArgumentValidator.validate(
				new Object[] {groupId, primaryKey}));

		inGroupArgumentValidator.validate(
			new Object[] {groupId, _addTestModel(_COMPANY_ID, groupId)});

		long otherCompanyPrimaryKey = _addTestModel(_COMPANY_ID + 1, groupId);

		Assert.assertThrows(
			PrincipalException.class,
			() -> inGroupArgumentValidator.validate(
				new Object[] {groupId, otherCompanyPrimaryKey}));
	}

	private void _testValidateZeroOrLess(ModelLookup modelLookup)
		throws Exception {

		InGroupArgumentValidator inGroupArgumentValidator =
			_createInGroupArgumentValidator(modelLookup);

		inGroupArgumentValidator.validate(
			new Object[] {RandomTestUtil.randomLong(), -1L});
		inGroupArgumentValidator.validate(
			new Object[] {RandomTestUtil.randomLong(), 0L});
	}

	private static final long _COMPANY_ID = RandomTestUtil.randomLong();

	private PermissionChecker _permissionChecker;
	private final Map<Serializable, PersistedModel> _persistedModels =
		new HashMap<>();
	private ServiceRegistration<?> _serviceRegistration;

	private interface TestModel {
	}

}