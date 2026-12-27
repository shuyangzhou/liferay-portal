/**
 * SPDX-FileCopyrightText: (c) 2000 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.document.library.opener.onedrive.web.internal;

import com.liferay.document.library.opener.constants.DLOpenerFileEntryReferenceConstants;
import com.liferay.document.library.opener.model.DLOpenerFileEntryReference;
import com.liferay.document.library.opener.onedrive.web.internal.background.task.UploadOneDriveDocumentBackgroundTaskExecutor;
import com.liferay.document.library.opener.onedrive.web.internal.configuration.DLOneDriveCompanyConfiguration;
import com.liferay.document.library.opener.onedrive.web.internal.constants.DLOpenerOneDriveConstants;
import com.liferay.document.library.opener.onedrive.web.internal.constants.OneDriveBackgroundTaskConstants;
import com.liferay.document.library.opener.onedrive.web.internal.exception.GraphServicePortalException;
import com.liferay.document.library.opener.onedrive.web.internal.exception.mapper.GraphServiceExceptionPortalExceptionMapper;
import com.liferay.document.library.opener.onedrive.web.internal.graph.IAuthenticationProviderImpl;
import com.liferay.document.library.opener.onedrive.web.internal.oauth.AccessToken;
import com.liferay.document.library.opener.onedrive.web.internal.oauth.OAuth2Manager;
import com.liferay.document.library.opener.service.DLOpenerFileEntryReferenceLocalService;
import com.liferay.petra.function.UnsafeSupplier;
import com.liferay.petra.string.StringBundler;
import com.liferay.petra.string.StringPool;
import com.liferay.portal.configuration.module.configuration.ConfigurationProvider;
import com.liferay.portal.kernel.backgroundtask.BackgroundTask;
import com.liferay.portal.kernel.backgroundtask.BackgroundTaskManager;
import com.liferay.portal.kernel.backgroundtask.constants.BackgroundTaskConstants;
import com.liferay.portal.kernel.backgroundtask.constants.BackgroundTaskContextMapConstants;
import com.liferay.portal.kernel.exception.PortalException;
import com.liferay.portal.kernel.module.configuration.ConfigurationException;
import com.liferay.portal.kernel.repository.model.FileEntry;
import com.liferay.portal.kernel.security.auth.PrincipalException;
import com.liferay.portal.kernel.service.ServiceContext;
import com.liferay.portal.kernel.util.FileUtil;
import com.liferay.portal.kernel.util.HashMapBuilder;
import com.liferay.portal.kernel.util.Validator;

import com.microsoft.graph.core.DefaultClientConfig;
import com.microsoft.graph.http.GraphServiceException;
import com.microsoft.graph.models.extensions.DriveItem;
import com.microsoft.graph.models.extensions.IGraphServiceClient;
import com.microsoft.graph.models.extensions.Permission;
import com.microsoft.graph.models.extensions.SharingLink;
import com.microsoft.graph.models.extensions.User;
import com.microsoft.graph.options.HeaderOption;
import com.microsoft.graph.requests.extensions.GraphServiceClient;
import com.microsoft.graph.requests.extensions.IDriveItemCreateLinkRequest;
import com.microsoft.graph.requests.extensions.IDriveItemRequest;
import com.microsoft.graph.requests.extensions.IDriveItemRequestBuilder;
import com.microsoft.graph.requests.extensions.IDriveItemStreamRequest;
import com.microsoft.graph.requests.extensions.IDriveItemStreamRequestBuilder;
import com.microsoft.graph.requests.extensions.IUserRequest;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.Serializable;

import java.util.Arrays;
import java.util.Locale;

import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Reference;

/**
 * @author Cristina González
 */
@Component(service = DLOpenerOneDriveManager.class)
public class DLOpenerOneDriveManager {

	public DLOpenerOneDriveFileReference checkOut(
			boolean cancelCheckOutOnError, FileEntry fileEntry, Locale locale,
			long userId)
		throws PortalException {

		BackgroundTask backgroundTask = _addBackgroundTask(
			cancelCheckOutOnError, fileEntry, locale, userId);

		_addPlaceholderDLOpenerFileEntryReference(fileEntry, userId);

		return new DLOpenerOneDriveFileReference(
			fileEntry.getFileEntryId(),
			new CachingUnsafeSupplier<>(
				() -> _getOneDriveFileTitle(userId, fileEntry)),
			() -> _getContentFile(userId, fileEntry),
			backgroundTask.getBackgroundTaskId());
	}

	public DLOpenerOneDriveFileReference createFile(
			long userId, FileEntry fileEntry, Locale locale)
		throws PortalException {

		BackgroundTask backgroundTask = _addBackgroundTask(
			false, fileEntry, locale, userId);

		_dlOpenerFileEntryReferenceLocalService.
			addPlaceholderDLOpenerFileEntryReference(
				userId, DLOpenerOneDriveConstants.ONE_DRIVE_REFERENCE_TYPE,
				fileEntry, DLOpenerFileEntryReferenceConstants.TYPE_NEW);

		return new DLOpenerOneDriveFileReference(
			fileEntry.getFileEntryId(),
			new CachingUnsafeSupplier<>(
				() -> _getOneDriveFileTitle(userId, fileEntry)),
			() -> _getContentFile(userId, fileEntry),
			backgroundTask.getBackgroundTaskId());
	}

	public void deleteFile(long userId, FileEntry fileEntry)
		throws PortalException {

		IDriveItemRequestBuilder iDriveItemRequestBuilder =
			_getIDriveItemRequestBuilder(userId, fileEntry);

		IDriveItemRequest iDriveItemRequest =
			iDriveItemRequestBuilder.buildRequest(
				Arrays.asList(
					new HeaderOption("Prefer", "bypass-shared-lock")));

		try {
			iDriveItemRequest.delete();

			_dlOpenerFileEntryReferenceLocalService.
				deleteDLOpenerFileEntryReference(
					DLOpenerOneDriveConstants.ONE_DRIVE_REFERENCE_TYPE,
					fileEntry);
		}
		catch (GraphServiceException graphServiceException) {
			GraphServicePortalException graphServicePortalException =
				GraphServiceExceptionPortalExceptionMapper.map(
					graphServiceException);

			if (graphServicePortalException instanceof
					GraphServicePortalException.ItemNotFound) {

				_dlOpenerFileEntryReferenceLocalService.
					deleteDLOpenerFileEntryReference(
						DLOpenerOneDriveConstants.ONE_DRIVE_REFERENCE_TYPE,
						fileEntry);
			}

			throw graphServicePortalException;
		}
	}

	public DLOpenerOneDriveFileReference getDLOpenerOneDriveFileReference(
			long userId, FileEntry fileEntry)
		throws PortalException {

		if (Validator.isNull(_getOneDriveReferenceKey(fileEntry))) {
			throw new IllegalArgumentException(
				StringBundler.concat(
					"File entry ", fileEntry.getFileEntryId(),
					" is not a OneDrive file"));
		}

		_getAccessToken(fileEntry.getCompanyId(), userId);

		return new DLOpenerOneDriveFileReference(
			fileEntry.getFileEntryId(),
			new CachingUnsafeSupplier<>(
				() -> _getOneDriveFileTitle(userId, fileEntry)),
			() -> _getContentFile(userId, fileEntry));
	}

	public String getOneDriveFileURL(long userId, FileEntry fileEntry)
		throws PortalException {

		IDriveItemRequestBuilder iDriveItemRequestBuilder =
			_getIDriveItemRequestBuilder(userId, fileEntry);

		IDriveItemCreateLinkRequest iDriveItemCreateLinkRequest =
			iDriveItemRequestBuilder.createLink(
				"edit", "organization"
			).buildRequest();

		try {
			Permission permission = iDriveItemCreateLinkRequest.post();

			SharingLink sharingLink = permission.link;

			return sharingLink.webUrl;
		}
		catch (GraphServiceException graphServiceException) {
			throw GraphServiceExceptionPortalExceptionMapper.map(
				graphServiceException);
		}
	}

	public User getUser(AccessToken accessToken) {
		IGraphServiceClient iGraphServiceClientBuilder =
			_getIGraphServiceClient(accessToken);

		IUserRequest iUserRequest = iGraphServiceClientBuilder.me(
		).buildRequest();

		return iUserRequest.get();
	}

	public boolean isConfigured(long companyId) throws ConfigurationException {
		DLOneDriveCompanyConfiguration dlOneDriveCompanyConfiguration =
			_configurationProvider.getCompanyConfiguration(
				DLOneDriveCompanyConfiguration.class, companyId);

		if (Validator.isNotNull(dlOneDriveCompanyConfiguration.clientId()) &&
			Validator.isNotNull(
				dlOneDriveCompanyConfiguration.clientSecret()) &&
			Validator.isNotNull(dlOneDriveCompanyConfiguration.tenant())) {

			return true;
		}

		return false;
	}

	public boolean isOneDriveFile(FileEntry fileEntry) {
		DLOpenerFileEntryReference dlOpenerFileEntryReference =
			_dlOpenerFileEntryReferenceLocalService.
				fetchDLOpenerFileEntryReference(
					DLOpenerOneDriveConstants.ONE_DRIVE_REFERENCE_TYPE,
					fileEntry);

		if (dlOpenerFileEntryReference != null) {
			return true;
		}

		return false;
	}

	private BackgroundTask _addBackgroundTask(
			boolean cancelCheckOutOnError, FileEntry fileEntry, Locale locale,
			long userId)
		throws PortalException {

		return _backgroundTaskManager.addBackgroundTask(
			userId, BackgroundTaskConstants.GROUP_ID_DEFAULT,
			StringBundler.concat(
				DLOpenerOneDriveManager.class.getSimpleName(), StringPool.POUND,
				fileEntry.getFileEntryId()),
			UploadOneDriveDocumentBackgroundTaskExecutor.class.getName(),
			HashMapBuilder.<String, Serializable>create(
				3
			).put(
				BackgroundTaskContextMapConstants.DELETE_ON_SUCCESS, true
			).put(
				OneDriveBackgroundTaskConstants.CANCEL_CHECKOUT_ON_ERROR,
				cancelCheckOutOnError
			).put(
				OneDriveBackgroundTaskConstants.FILE_ENTRY_ID,
				fileEntry.getFileEntryId()
			).put(
				OneDriveBackgroundTaskConstants.LOCALE, locale
			).put(
				OneDriveBackgroundTaskConstants.USER_ID, userId
			).build(),
			new ServiceContext());
	}

	private void _addPlaceholderDLOpenerFileEntryReference(
			FileEntry fileEntry, long userId)
		throws PortalException {

		DLOpenerFileEntryReference dlOpenerFileEntryReference =
			_dlOpenerFileEntryReferenceLocalService.
				fetchDLOpenerFileEntryReference(
					DLOpenerOneDriveConstants.ONE_DRIVE_REFERENCE_TYPE,
					fileEntry);

		if (dlOpenerFileEntryReference == null) {
			_dlOpenerFileEntryReferenceLocalService.
				addPlaceholderDLOpenerFileEntryReference(
					userId, DLOpenerOneDriveConstants.ONE_DRIVE_REFERENCE_TYPE,
					fileEntry, DLOpenerFileEntryReferenceConstants.TYPE_EDIT);
		}
	}

	private AccessToken _getAccessToken(long companyId, long userId)
		throws PortalException {

		AccessToken accessToken = _oAuth2Manager.getAccessToken(
			companyId, userId);

		if (accessToken == null) {
			throw new PrincipalException(
				StringBundler.concat(
					"User ", userId,
					" does not have a valid OneDrive access token"));
		}

		return accessToken;
	}

	private File _getContentFile(long userId, FileEntry fileEntry)
		throws PortalException {

		try {
			IDriveItemRequestBuilder iDriveItemRequestBuilder =
				_getIDriveItemRequestBuilder(userId, fileEntry);

			IDriveItemStreamRequestBuilder iDriveItemStreamRequestBuilder =
				iDriveItemRequestBuilder.content();

			IDriveItemStreamRequest iDriveItemStreamRequest =
				iDriveItemStreamRequestBuilder.buildRequest();

			try (InputStream inputStream = iDriveItemStreamRequest.get()) {
				return FileUtil.createTempFile(inputStream);
			}
		}
		catch (GraphServiceException graphServiceException) {
			throw GraphServiceExceptionPortalExceptionMapper.map(
				graphServiceException);
		}
		catch (IOException ioException) {
			throw new PortalException(ioException);
		}
	}

	private IDriveItemRequestBuilder _getIDriveItemRequestBuilder(
			long userId, FileEntry fileEntry)
		throws PortalException {

		IGraphServiceClient iGraphServiceClientBuilder =
			_getIGraphServiceClient(
				_getAccessToken(fileEntry.getCompanyId(), userId));

		return iGraphServiceClientBuilder.me(
		).drive(
		).items(
			_getOneDriveReferenceKey(fileEntry)
		);
	}

	private IGraphServiceClient _getIGraphServiceClient(
		AccessToken accessToken) {

		return GraphServiceClient.fromConfig(
			DefaultClientConfig.createWithAuthenticationProvider(
				new IAuthenticationProviderImpl(accessToken)));
	}

	private String _getOneDriveFileTitle(long userId, FileEntry fileEntry)
		throws PortalException {

		try {
			IDriveItemRequestBuilder iDriveItemRequestBuilder =
				_getIDriveItemRequestBuilder(userId, fileEntry);

			IDriveItemRequest iDriveItemRequest =
				iDriveItemRequestBuilder.buildRequest();

			DriveItem driveItem = iDriveItemRequest.get();

			return driveItem.name;
		}
		catch (GraphServiceException graphServiceException) {
			throw GraphServiceExceptionPortalExceptionMapper.map(
				graphServiceException);
		}
	}

	private String _getOneDriveReferenceKey(FileEntry fileEntry)
		throws PortalException {

		DLOpenerFileEntryReference dlOpenerFileEntryReference =
			_dlOpenerFileEntryReferenceLocalService.
				getDLOpenerFileEntryReference(
					DLOpenerOneDriveConstants.ONE_DRIVE_REFERENCE_TYPE,
					fileEntry);

		return dlOpenerFileEntryReference.getReferenceKey();
	}

	@Reference
	private BackgroundTaskManager _backgroundTaskManager;

	@Reference
	private ConfigurationProvider _configurationProvider;

	@Reference
	private DLOpenerFileEntryReferenceLocalService
		_dlOpenerFileEntryReferenceLocalService;

	@Reference
	private OAuth2Manager _oAuth2Manager;

	private static class CachingUnsafeSupplier<T, E extends PortalException>
		implements UnsafeSupplier<T, E> {

		public CachingUnsafeSupplier(UnsafeSupplier<T, E> unsafeSupplier) {
			_unsafeSupplier = unsafeSupplier;
		}

		@Override
		public T get() throws E {
			if (_value != null) {
				return _value;
			}

			_value = _unsafeSupplier.get();

			return _value;
		}

		private final UnsafeSupplier<T, E> _unsafeSupplier;
		private T _value;

	}

}