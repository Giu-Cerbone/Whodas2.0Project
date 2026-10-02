package it.whodas.questionnaire.mapper;

import it.whodas.common.dto.QuestionnaireItemDto;
import it.whodas.questionnaire.domain.QuestionnaireItem;
import java.util.ArrayList;
import java.util.List;
import javax.annotation.processing.Generated;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2026-10-03T01:16:23+0200",
    comments = "version: 1.6.3, compiler: javac, environment: Java 26.0.2.1 (Oracle Corporation)"
)
@Component
public class QuestionnaireItemMapperImpl implements QuestionnaireItemMapper {

    @Override
    public QuestionnaireItemDto toDto(QuestionnaireItem entity) {
        if ( entity == null ) {
            return null;
        }

        QuestionnaireItemDto questionnaireItemDto = new QuestionnaireItemDto();

        questionnaireItemDto.setCode( entity.getItemCode() );
        questionnaireItemDto.setText( entity.getQuestionText() );
        questionnaireItemDto.setDomain( entity.getDomain() );
        questionnaireItemDto.setDomainLabel( entity.getDomainLabel() );
        questionnaireItemDto.setDomainLabelIt( entity.getDomainLabelIt() );
        questionnaireItemDto.setQuestionTextIt( entity.getQuestionTextIt() );
        questionnaireItemDto.setIcfCode( entity.getIcfCode() );
        questionnaireItemDto.setItemGroup( entity.getItemGroup() );
        questionnaireItemDto.setOrderNum( entity.getOrderNum() );
        questionnaireItemDto.setResponseType( entity.getResponseType() );

        return questionnaireItemDto;
    }

    @Override
    public List<QuestionnaireItemDto> toDtoList(List<QuestionnaireItem> entities) {
        if ( entities == null ) {
            return null;
        }

        List<QuestionnaireItemDto> list = new ArrayList<QuestionnaireItemDto>( entities.size() );
        for ( QuestionnaireItem questionnaireItem : entities ) {
            list.add( toDto( questionnaireItem ) );
        }

        return list;
    }

    @Override
    public QuestionnaireItem toEntity(QuestionnaireItemDto dto) {
        if ( dto == null ) {
            return null;
        }

        QuestionnaireItem questionnaireItem = new QuestionnaireItem();

        questionnaireItem.setItemCode( dto.getCode() );
        questionnaireItem.setQuestionText( dto.getText() );
        questionnaireItem.setDomain( dto.getDomain() );
        questionnaireItem.setDomainLabel( dto.getDomainLabel() );
        questionnaireItem.setDomainLabelIt( dto.getDomainLabelIt() );
        questionnaireItem.setQuestionTextIt( dto.getQuestionTextIt() );
        questionnaireItem.setIcfCode( dto.getIcfCode() );
        questionnaireItem.setItemGroup( dto.getItemGroup() );
        questionnaireItem.setOrderNum( dto.getOrderNum() );
        questionnaireItem.setResponseType( dto.getResponseType() );

        return questionnaireItem;
    }

    @Override
    public void update(QuestionnaireItemDto dto, QuestionnaireItem entity) {
        if ( dto == null ) {
            return;
        }

        if ( dto.getText() != null ) {
            entity.setQuestionText( dto.getText() );
        }
        if ( dto.getDomain() != null ) {
            entity.setDomain( dto.getDomain() );
        }
        if ( dto.getDomainLabel() != null ) {
            entity.setDomainLabel( dto.getDomainLabel() );
        }
        if ( dto.getDomainLabelIt() != null ) {
            entity.setDomainLabelIt( dto.getDomainLabelIt() );
        }
        if ( dto.getQuestionTextIt() != null ) {
            entity.setQuestionTextIt( dto.getQuestionTextIt() );
        }
        if ( dto.getIcfCode() != null ) {
            entity.setIcfCode( dto.getIcfCode() );
        }
        if ( dto.getItemGroup() != null ) {
            entity.setItemGroup( dto.getItemGroup() );
        }
        if ( dto.getOrderNum() != null ) {
            entity.setOrderNum( dto.getOrderNum() );
        }
        if ( dto.getResponseType() != null ) {
            entity.setResponseType( dto.getResponseType() );
        }
    }
}
