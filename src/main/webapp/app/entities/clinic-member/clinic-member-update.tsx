import React, { useEffect } from 'react';
import { Button, Col, FormText, Row } from 'react-bootstrap';
import { Translate, ValidatedField, ValidatedForm, translate } from 'react-jhipster';
import { Link, useNavigate, useParams } from 'react-router';

import { FontAwesomeIcon } from '@fortawesome/react-fontawesome';

import { useAppDispatch, useAppSelector } from 'app/config/store';
import { getEntities as getClinics } from 'app/entities/clinic/clinic.reducer';
import { getEntities as getUserProfiles } from 'app/entities/user-profile/user-profile.reducer';
import { MemberRole } from 'app/shared/model/enumerations/member-role.model';
import { MemberStatus } from 'app/shared/model/enumerations/member-status.model';

import { createEntity, getEntity, reset, updateEntity } from './clinic-member.reducer';

export const ClinicMemberUpdate = () => {
  const dispatch = useAppDispatch();

  const navigate = useNavigate();

  const { id } = useParams<'id'>();
  const isNew = id === undefined;

  const clinics = useAppSelector(state => state.clinic.entities);
  const userProfiles = useAppSelector(state => state.userProfile.entities);
  const clinicMemberEntity = useAppSelector(state => state.clinicMember.entity);
  const loading = useAppSelector(state => state.clinicMember.loading);
  const updating = useAppSelector(state => state.clinicMember.updating);
  const updateSuccess = useAppSelector(state => state.clinicMember.updateSuccess);
  const memberRoleValues = Object.keys(MemberRole);
  const memberStatusValues = Object.keys(MemberStatus);

  const handleClose = () => {
    navigate('/clinic-member');
  };

  useEffect(() => {
    if (isNew) {
      dispatch(reset());
    } else {
      dispatch(getEntity(id));
    }

    dispatch(getClinics({}));
    dispatch(getUserProfiles({}));
  }, []);

  useEffect(() => {
    if (updateSuccess) {
      handleClose();
    }
  }, [updateSuccess]);

  const saveEntity = values => {
    if (values.id !== undefined && typeof values.id !== 'number') {
      values.id = Number(values.id);
    }

    const entity = {
      ...clinicMemberEntity,
      ...values,
      clinic: clinics.find(it => it.id.toString() === values.clinic?.toString()),
      userProfile: userProfiles.find(it => it.id.toString() === values.userProfile?.toString()),
    };

    if (isNew) {
      dispatch(createEntity(entity));
    } else {
      dispatch(updateEntity(entity));
    }
  };

  const defaultValues = () =>
    isNew
      ? {}
      : {
          role: 'OWNER',
          status: 'ACTIVE',
          ...clinicMemberEntity,
          clinic: clinicMemberEntity?.clinic?.id,
          userProfile: clinicMemberEntity?.userProfile?.id,
        };

  return (
    <div>
      <Row className="justify-content-center">
        <Col md="8">
          <h2 id="clinicosApp.clinicMember.home.createOrEditLabel" data-cy="ClinicMemberCreateUpdateHeading">
            <Translate contentKey="clinicosApp.clinicMember.home.createOrEditLabel">Create or edit a ClinicMember</Translate>
          </h2>
        </Col>
      </Row>
      <Row className="justify-content-center">
        <Col md="8">
          {loading ? (
            <p>Loading...</p>
          ) : (
            <ValidatedForm defaultValues={defaultValues()} onSubmit={saveEntity}>
              {!isNew && (
                <ValidatedField
                  name="id"
                  required
                  readOnly
                  id="clinic-member-id"
                  label={translate('global.field.id')}
                  validate={{ required: true }}
                />
              )}
              <ValidatedField
                label={translate('clinicosApp.clinicMember.role')}
                id="clinic-member-role"
                name="role"
                data-cy="role"
                type="select"
              >
                {memberRoleValues.map(memberRole => (
                  <option value={memberRole} key={memberRole}>
                    {translate(`clinicosApp.MemberRole.${memberRole}`)}
                  </option>
                ))}
              </ValidatedField>
              <ValidatedField
                label={translate('clinicosApp.clinicMember.status')}
                id="clinic-member-status"
                name="status"
                data-cy="status"
                type="select"
              >
                {memberStatusValues.map(memberStatus => (
                  <option value={memberStatus} key={memberStatus}>
                    {translate(`clinicosApp.MemberStatus.${memberStatus}`)}
                  </option>
                ))}
              </ValidatedField>
              <ValidatedField
                id="clinic-member-clinic"
                name="clinic"
                data-cy="clinic"
                label={translate('clinicosApp.clinicMember.clinic')}
                type="select"
                required
              >
                <option value="" key="0" />
                {clinics
                  ? clinics.map(otherEntity => (
                      <option value={otherEntity.id} key={otherEntity.id}>
                        {otherEntity.name}
                      </option>
                    ))
                  : null}
              </ValidatedField>
              <FormText>
                <Translate contentKey="entity.validation.required">This field is required.</Translate>
              </FormText>
              <ValidatedField
                id="clinic-member-userProfile"
                name="userProfile"
                data-cy="userProfile"
                label={translate('clinicosApp.clinicMember.userProfile')}
                type="select"
                required
              >
                <option value="" key="0" />
                {userProfiles
                  ? userProfiles.map(otherEntity => (
                      <option value={otherEntity.id} key={otherEntity.id}>
                        {otherEntity.fullName}
                      </option>
                    ))
                  : null}
              </ValidatedField>
              <FormText>
                <Translate contentKey="entity.validation.required">This field is required.</Translate>
              </FormText>
              <Button as={Link as any} id="cancel-save" data-cy="entityCreateCancelButton" to="/clinic-member" replace variant="info">
                <FontAwesomeIcon icon="arrow-left" />
                &nbsp;
                <span className="d-none d-md-inline">
                  <Translate contentKey="entity.action.back">Back</Translate>
                </span>
              </Button>
              &nbsp;
              <Button variant="primary" id="save-entity" data-cy="entityCreateSaveButton" type="submit" disabled={updating}>
                <FontAwesomeIcon icon="save" />
                &nbsp;
                <Translate contentKey="entity.action.save">Save</Translate>
              </Button>
            </ValidatedForm>
          )}
        </Col>
      </Row>
    </div>
  );
};

export default ClinicMemberUpdate;
