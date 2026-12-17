/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.portal.spring.aop;

import com.liferay.document.library.kernel.model.DLFolder;
import com.liferay.portal.kernel.aop.GroupScope;
import com.liferay.portal.kernel.aop.InCompany;
import com.liferay.portal.kernel.aop.ModelLookup;
import com.liferay.portal.kernel.exception.NoSuchModelException;
import com.liferay.portal.kernel.model.BaseModel;
import com.liferay.portal.kernel.model.Group;
import com.liferay.portal.kernel.model.GroupedModel;
import com.liferay.portal.kernel.model.PersistedModel;
import com.liferay.portal.kernel.model.Repository;
import com.liferay.portal.kernel.model.RepositoryEntry;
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

import java.lang.annotation.Annotation;
import java.lang.reflect.Method;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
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
public class ArgumentValidatorUtilTest {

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

		_registerPersistedModelLocalService(DLFolder.class);
		_registerPersistedModelLocalService(Group.class);
		_registerPersistedModelLocalService(Repository.class);
		_registerPersistedModelLocalService(RepositoryEntry.class);
	}

	@After
	public void tearDown() {
		PermissionThreadLocal.setPermissionChecker(_permissionChecker);

		for (ServiceRegistration<?> serviceRegistration :
				_serviceRegistrations) {

			serviceRegistration.unregister();
		}
	}

	@Test
	public void testGetGroupId() {
		long groupId = RandomTestUtil.randomLong();

		Assert.assertEquals(
			groupId,
			ArgumentValidatorUtil.getGroupId(
				_createBaseModel(_COMPANY_ID, groupId)));
		Assert.assertEquals(
			groupId,
			ArgumentValidatorUtil.getGroupId(
				_createPersistedModel(_COMPANY_ID, groupId)));
	}

	@Test
	public void testGetPersistedModel() throws Exception {
		long groupId = _addPersistedModel(
			Group.class, _createPersistedModel(_COMPANY_ID, 0));

		_testGetPersistedModel(Group.class, Repository.class, groupId);

		long repositoryEntryId = _addPersistedModel(
			RepositoryEntry.class,
			_createPersistedModel(_COMPANY_ID, RandomTestUtil.randomLong()));

		_testGetPersistedModel(
			RepositoryEntry.class, DLFolder.class, repositoryEntryId);

		long primaryKey = RandomTestUtil.randomLong();

		Assert.assertNull(
			ArgumentValidatorUtil.getPersistedModel(
				DLFolder.class, primaryKey, ModelLookup.FETCH));

		Assert.assertThrows(
			NoSuchModelException.class,
			() -> ArgumentValidatorUtil.getPersistedModel(
				DLFolder.class, primaryKey, ModelLookup.GET));
	}

	@Test
	public void testValidateFallbackOfAnotherCompany() throws Exception {
		Method method = TestService.class.getMethod("test", long.class);

		Annotation[][] parameterAnnotations = method.getParameterAnnotations();

		InCompany inCompany = (InCompany)parameterAnnotations[0][0];

		long groupId = _addPersistedModel(
			Group.class, _createPersistedModel(_COMPANY_ID + 1, 0));

		InCompanyArgumentValidator inCompanyArgumentValidator =
			new InCompanyArgumentValidator();

		Assert.assertThrows(
			PrincipalException.class,
			() -> inCompanyArgumentValidator.validate(
				inCompany, groupId,
				new ArgumentValidationContext() {

					@Override
					public GroupScope getGroupScope() {
						throw new UnsupportedOperationException();
					}

					@Override
					public long getGroupScopeArgument() {
						throw new UnsupportedOperationException();
					}

					@Override
					public ModelLookup getModelLookup(ModelLookup modelLookup) {
						return ModelLookup.GET;
					}

				}));
	}

	private long _addPersistedModel(
		Class<?> modelClass, PersistedModel persistedModel) {

		long primaryKey = RandomTestUtil.randomLong();

		Map<Serializable, PersistedModel> persistedModels =
			_persistedModelsMap.get(modelClass);

		persistedModels.put(primaryKey, persistedModel);

		return primaryKey;
	}

	private PersistedModel _createBaseModel(long companyId, long groupId) {
		return (PersistedModel)ProxyUtil.newProxyInstance(
			ArgumentValidatorUtilTest.class.getClassLoader(),
			new Class<?>[] {
				BaseModel.class, PersistedModel.class, ShardedModel.class
			},
			(proxy, method, arguments) -> {
				String methodName = method.getName();

				if (methodName.equals("getCompanyId")) {
					return companyId;
				}

				if (methodName.equals("getModelAttributes")) {
					return Collections.singletonMap("groupId", groupId);
				}

				throw new UnsupportedOperationException(methodName);
			});
	}

	private PersistedModel _createPersistedModel(long companyId, long groupId) {
		return (PersistedModel)ProxyUtil.newProxyInstance(
			ArgumentValidatorUtilTest.class.getClassLoader(),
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
			});
	}

	private void _registerPersistedModelLocalService(Class<?> modelClass) {
		Map<Serializable, PersistedModel> persistedModels = new HashMap<>();

		_persistedModelsMap.put(modelClass, persistedModels);

		BundleContext bundleContext = SystemBundleUtil.getBundleContext();

		_serviceRegistrations.add(
			bundleContext.registerService(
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

						return persistedModels.get(primaryKeyObj);
					}

					@Override
					public PersistedModel getPersistedModel(
							Serializable primaryKeyObj)
						throws NoSuchModelException {

						PersistedModel persistedModel = persistedModels.get(
							primaryKeyObj);

						if (persistedModel == null) {
							throw new NoSuchModelException();
						}

						return persistedModel;
					}

				},
				MapUtil.singletonDictionary(
					"model.class.name", modelClass.getName())));
	}

	private void _testGetPersistedModel(
			Class<?> fallbackModelClass, Class<?> modelClass, long primaryKey)
		throws Exception {

		Map<Serializable, PersistedModel> persistedModels =
			_persistedModelsMap.get(fallbackModelClass);

		PersistedModel persistedModel = persistedModels.get(primaryKey);

		Assert.assertSame(
			persistedModel,
			ArgumentValidatorUtil.getPersistedModel(
				modelClass, primaryKey, ModelLookup.FETCH));
		Assert.assertSame(
			persistedModel,
			ArgumentValidatorUtil.getPersistedModel(
				modelClass, primaryKey, ModelLookup.GET));
	}

	private static final long _COMPANY_ID = RandomTestUtil.randomLong();

	private PermissionChecker _permissionChecker;
	private final Map<Class<?>, Map<Serializable, PersistedModel>>
		_persistedModelsMap = new HashMap<>();
	private final List<ServiceRegistration<?>> _serviceRegistrations =
		new ArrayList<>();

	private interface TestService {

		public void test(
			@InCompany(model = Repository.class) long repositoryId);

	}

}